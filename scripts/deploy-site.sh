#!/usr/bin/env bash
# Builds the website and publishes it to AWS Amplify.
# Needs a current sign-in: aws sso login --profile skdaddle
set -euo pipefail

cd "$(dirname "$0")/.."

export AWS_PROFILE="${AWS_PROFILE:-skdaddle}"
export AWS_REGION="${AWS_REGION:-us-east-2}"
APP_NAME="spellit"
BRANCH="main"

APP_ID="${AMPLIFY_APP_ID:-$(aws amplify list-apps --max-results 100 \
  --query "apps[?name=='$APP_NAME'].appId" --output text)}"
if [[ -z "$APP_ID" || "$APP_ID" == "None" || "$APP_ID" == *[[:space:]]* ]]; then
  echo "Expected exactly one Amplify app named $APP_NAME, found: ${APP_ID:-none}" >&2
  exit 1
fi

npm run build

WORK="$(mktemp -d)"
trap 'rm -rf "$WORK"' EXIT
(cd out && zip -qr "$WORK/site.zip" .)

read -r JOB_ID UPLOAD_URL < <(aws amplify create-deployment \
  --app-id "$APP_ID" --branch-name "$BRANCH" \
  --query "[jobId, zipUploadUrl]" --output text)
curl -fsS -T "$WORK/site.zip" "$UPLOAD_URL"
aws amplify start-deployment --app-id "$APP_ID" --branch-name "$BRANCH" \
  --job-id "$JOB_ID" >/dev/null

for _ in $(seq 1 60); do
  STATUS="$(aws amplify get-job --app-id "$APP_ID" --branch-name "$BRANCH" \
    --job-id "$JOB_ID" --query "job.summary.status" --output text)"
  case "$STATUS" in
    SUCCEED) echo "Published https://$BRANCH.$APP_ID.amplifyapp.com"; exit 0 ;;
    FAILED | CANCELLED) echo "Deployment $JOB_ID: $STATUS" >&2; exit 1 ;;
  esac
  sleep 5
done
echo "Deployment $JOB_ID is still $STATUS after 5 minutes" >&2
exit 1
