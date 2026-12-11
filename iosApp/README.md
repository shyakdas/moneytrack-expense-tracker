# MoneyTrack for iPhone

This is the start of the iOS app. It already runs the shared Kotlin code from `shared/`, so the
voice expense parser understands the same 23 languages as the Android app.

## Run it

You need an Apple Silicon Mac with Xcode 16 or newer and JDK 21 (the shared framework is built for
Apple Silicon simulators and real iPhones, not Intel simulators).

```bash
brew install xcodegen
cd iosApp
xcodegen generate
open MoneyTrack.xcodeproj
```

Pick an iPhone simulator and press Run. Xcode runs `./gradlew :shared:embedAndSignAppleFrameworkForXcode`
before it compiles Swift, which builds the `Shared` framework from `shared/`.

## What's next

- Port the Home, Activity and Add expense screens (Compose Multiplatform or SwiftUI).
- Move the Room database and repositories into `shared/` so data and sync work the same on every phone.
- Use Apple's Speech framework for voice input and pass the text to `VoiceExpenseReader`.
- An Apple Developer account is needed only to put the app on a real iPhone or in the App Store.
