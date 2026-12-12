// Copyright (c) 2026 shyakdas

import AppIntents
import Combine

/// Asks the open app to get ready for a new expense. The Back Tap shortcut and Siri both end up here.
@MainActor
final class QuickAdd: ObservableObject {
    static let shared = QuickAdd()

    /// Changes every time a shortcut asks to add an expense, so the screen can react even to the same text twice.
    @Published private(set) var requestID = UUID()
    private(set) var sentence = ""

    func request(sentence: String) {
        self.sentence = sentence
        requestID = UUID()
    }
}

/// "Add expense" opens MoneyTrack with the expense box focused, ready to type or dictate.
/// It shows up in the Shortcuts app, so it can be set as an iPhone Back Tap action:
/// Settings > Accessibility > Touch > Back Tap > Double Tap > Add expense.
struct AddExpenseIntent: AppIntent {
    static var title: LocalizedStringResource = "Add expense"
    static var description = IntentDescription("Opens MoneyTrack ready to add an expense.")
    static var openAppWhenRun = true

    @Parameter(title: "What you spent")
    var sentence: String?

    @MainActor
    func perform() async throws -> some IntentResult {
        QuickAdd.shared.request(sentence: sentence ?? "")
        return .result()
    }
}

/// Makes "Add expense" ready in Shortcuts and Siri without any setup.
struct MoneyTrackShortcuts: AppShortcutsProvider {
    static var appShortcuts: [AppShortcut] {
        AppShortcut(
            intent: AddExpenseIntent(),
            phrases: [
                "Add an expense in \(.applicationName)",
                "Log spending in \(.applicationName)",
            ]
        )
    }
}
