# iosApp

This directory is the Xcode project shell that hosts the Nova Mobile iOS app. It is **not** part of the Gradle build.

## Setup

1. In Android Studio, use the Kotlin Multiplatform wizard (`File → New → New Project → Kotlin Multiplatform App`) to add an **iOS App** target pointing at the `composeApp` module. The wizard generates `iosApp/` for you.

2. Alternatively, create the iOS app target manually:
   - In Xcode, create a new iOS App named `iosApp` in this directory.
   - Set the bundle identifier to `com.nova.mobile`.
   - Add the `ComposeApp` framework produced by `./gradlew :composeApp:generateAppleFrameworkForXcode` to **Frameworks, Libraries, and Embedded Content**.
   - In the App target settings, set **Info.plist File** to `iosApp/Info.plist`.
   - In **Signing & Capabilities**, add the **App Sandbox** capability and enable **Network (Client)**, **Network (Server)**, and **User Selected File (Read/Write)** (matches `entitlements.plist`).
   - Set the **Run Script** build phase to call `./gradlew :composeApp:generateAppleFrameworkForXcode -Pkotlin.native.cocoapods.platform=$PLATFORM_NAME`.

3. Set `MainViewController()` as the root view controller. In Swift:
   ```swift
   import ComposeApp
   import UIKit

   @main
   class AppDelegate: UIResponder, UIApplicationDelegate {
       var window: UIWindow?
       func application(_ application: UIApplication, didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]? = nil) -> Bool {
           window = UIWindow(frame: UIScreen.main.bounds)
           window?.rootViewController = MainViewControllerKt.MainViewController()
           window?.makeKeyAndVisible()
           return true
       }
   }
   ```

## Build

```bash
./gradlew :composeApp:generateAppleFrameworkForXcode
open iosApp/iosApp.xcodeproj   # then ⌘R to run
```

## Notes

- The current scaffold provides a Kotlin `MainViewController` in `composeApp/src/iosMain/`.
- Player and download manager are stubbed on iOS — extend `IosPlayerController` and `IosDownloadManager` with AVPlayer / AVAssetDownloadTask for production.
- Persistence on iOS uses an in-memory store backed by `NSUserDefaults` (`IOSLocalDataSource`). Replace with Core Data or a SQLite-based store for production.
