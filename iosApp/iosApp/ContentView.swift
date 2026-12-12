// Copyright (c) 2026 shyakdas

import Combine
import Shared
import SwiftUI

/// First iPhone screen: type an expense the way you'd say it and see what MoneyTrack understood.
/// It runs the same Kotlin parser as the Android app, so all 23 languages work here too.
struct ContentView: View {
    @State private var sentence = ""
    @FocusState private var isTyping: Bool
    @ObservedObject private var quickAdd = QuickAdd.shared

    private let reader = VoiceExpenseReader()
    private let categories = [
        "Food", "Transport", "Shopping", "Bills", "Rent", "Health",
        "Entertainment", "Education", "Subscription", "Others",
    ]

    private var draft: VoiceExpenseDraft? {
        let text = sentence.trimmingCharacters(in: .whitespaces)
        guard !text.isEmpty else { return nil }
        let now = Int64(Date().timeIntervalSince1970 * 1000)
        return reader.read(text: text, categories: categories, nowEpochMillis: now)
    }

    var body: some View {
        NavigationStack {
            Form {
                Section("Your expense") {
                    TextField("spent 250 on lunch via GPay yesterday", text: $sentence, axis: .vertical)
                        .focused($isTyping)
                        .accessibilityLabel("Your expense")
                }
                if let draft {
                    Section("MoneyTrack heard") {
                        row("Language", draft.language.nativeName)
                        row("Amount", draft.amount.map { String(format: "%.2f", $0.doubleValue) })
                        row("Category", draft.categoryName)
                        row("New category", draft.newCategoryName)
                        row("Paid with", draft.paymentMethod?.label)
                        if draft.isAmountUncertain {
                            Label("Check the amount", systemImage: "exclamationmark.circle")
                        }
                    }
                }
            }
            .navigationTitle("MoneyTrack")
            // The Back Tap shortcut or Siri asked for a new expense: start fresh and focus the box.
            .onReceive(quickAdd.$requestID.dropFirst()) { _ in
                sentence = quickAdd.sentence
                isTyping = true
            }
        }
    }

    @ViewBuilder
    private func row(_ title: String, _ value: String?) -> some View {
        if let value, !value.isEmpty {
            LabeledContent(title, value: value)
        }
    }
}
