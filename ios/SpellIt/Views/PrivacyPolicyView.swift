import SwiftUI

/// The full policy as text, so reading it never sends a child to a website.
struct PrivacyPolicyView: View {
    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 14) {
                Text("Last updated \(PrivacyPolicy.updated)")
                    .font(.footnote)
                    .foregroundStyle(Color.mutedInk)
                Text(PrivacyPolicy.intro)
                ForEach(PrivacyPolicy.sections, id: \.title) { section in
                    Text(section.title)
                        .font(.system(.title3, design: .rounded, weight: .semibold))
                        .padding(.top, 10)
                        .accessibilityAddTraits(.isHeader)
                    ForEach(section.paragraphs, id: \.self) { paragraph in
                        // An address shrinks to fit its line. Wrapping it would add
                        // a hyphen that someone could copy as part of it.
                        let isAddress = !paragraph.contains(" ")
                        // A plain string, so that addresses are not links.
                        Text(verbatim: paragraph)
                            .lineLimit(isAddress ? 1 : nil)
                            .minimumScaleFactor(isAddress ? 0.3 : 1)
                    }
                }
            }
            .font(.body)
            .foregroundStyle(Color.ink)
            .frame(maxWidth: 640, alignment: .leading)
            .padding(20)
            .frame(maxWidth: .infinity)
        }
        .background(Color.paper)
        .navigationTitle("Privacy policy")
        .navigationBarTitleDisplayMode(.inline)
    }
}
