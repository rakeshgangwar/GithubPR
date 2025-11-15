# Development Guide

This guide provides comprehensive instructions for setting up your development environment, understanding the build process, and contributing to the GitHub PR Viewer project.

## Table of Contents

1. [Prerequisites](#prerequisites)
2. [Environment Setup](#environment-setup)
3. [Building the Project](#building-the-project)
4. [Running the Application](#running-the-application)
5. [Development Workflow](#development-workflow)
6. [Testing](#testing)
7. [Code Style & Conventions](#code-style--conventions)
8. [Debugging](#debugging)
9. [Common Development Tasks](#common-development-tasks)
10. [Troubleshooting](#troubleshooting)
11. [Dependencies](#dependencies)
12. [Release Process](#release-process)

## Prerequisites

### Required Software

#### Android Studio
- **Version**: Arctic Fox (2020.3.1) or higher
- **Download**: [https://developer.android.com/studio](https://developer.android.com/studio)
- **Components to install**:
  - Android SDK Platform 28 (Android 9.0)
  - Android SDK Build-Tools 28.0.3+
  - Android Emulator
  - Android SDK Platform-Tools
  - Intel x86 Emulator Accelerator (HAXM) - for Intel CPUs

#### Java Development Kit (JDK)
- **Version**: JDK 8 (1.8) or higher
- **Recommendation**: JDK 11 for better performance
- **Download**: [https://adoptium.net/](https://adoptium.net/)
- **Verify installation**:
  ```bash
  java -version
  javac -version
  ```

#### Kotlin Plugin
- **Version**: 1.3.11 or higher
- Usually bundled with Android Studio
- Verify in: Android Studio → Preferences → Plugins → Kotlin

### Optional but Recommended

- **Git**: Version control (2.x+)
- **Gradle**: Build tool (wrapper included, but CLI useful for debugging)
- **ADB**: Android Debug Bridge (included in SDK Platform-Tools)
- **Scrcpy**: Screen mirroring for testing - [https://github.com/Genymobile/scrcpy](https://github.com/Genymobile/scrcpy)

### GitHub Account
- Create a personal access token for API access
- Permissions needed: `public_repo`, `read:user`
- Generate at: [https://github.com/settings/tokens](https://github.com/settings/tokens)

## Environment Setup

### 1. Clone the Repository

```bash
# Clone via HTTPS
git clone https://github.com/yourusername/GithubPR.git

# Or via SSH
git clone git@github.com:yourusername/GithubPR.git

# Navigate to project directory
cd GithubPR
```

### 2. Configure API Key

The app requires a GitHub Personal Access Token for API access.

#### Option A: Build Configuration (Simple)

Edit `app/build.gradle`:

```gradle
android {
    defaultConfig {
        // Replace with your token
        buildConfigField "String", "API_KEY", "\"ghp_your_token_here\""
    }
}
```

**⚠️ Warning**: Never commit your token to version control!

#### Option B: local.properties (Recommended)

1. Create/edit `local.properties` in the project root:
   ```properties
   # Android SDK location (added automatically)
   sdk.dir=/path/to/Android/sdk

   # Add your GitHub token
   github.api.key=ghp_your_token_here
   ```

2. Modify `app/build.gradle` to read from properties:
   ```gradle
   def localProperties = new Properties()
   localProperties.load(new FileInputStream(rootProject.file("local.properties")))

   android {
       defaultConfig {
           buildConfigField "String", "API_KEY", "\"${localProperties['github.api.key']}\""
       }
   }
   ```

3. Add `local.properties` to `.gitignore`:
   ```gitignore
   local.properties
   ```

#### Option C: Environment Variable (CI/CD)

```bash
# Set environment variable
export GITHUB_API_KEY="ghp_your_token_here"
```

Modify `app/build.gradle`:
```gradle
android {
    defaultConfig {
        buildConfigField "String", "API_KEY", "\"${System.getenv('GITHUB_API_KEY') ?: ''}\""
    }
}
```

### 3. Open in Android Studio

1. Launch Android Studio
2. Click **Open an existing project**
3. Navigate to the cloned `GithubPR` directory
4. Click **OK**
5. Wait for Gradle sync to complete (may take several minutes)

### 4. Configure Emulator or Device

#### Using Android Emulator:

1. Open AVD Manager: **Tools → AVD Manager**
2. Click **Create Virtual Device**
3. Select a device (e.g., Pixel 4)
4. Choose a system image:
   - **API Level 28** (Android 9.0) - Target SDK
   - **API Level 23+** - Minimum requirement
5. Click **Finish**

#### Using Physical Device:

1. Enable **Developer Options** on your Android device:
   - Go to **Settings → About Phone**
   - Tap **Build Number** 7 times
2. Enable **USB Debugging**:
   - Go to **Settings → Developer Options**
   - Toggle **USB Debugging** ON
3. Connect device via USB
4. Accept the debugging authorization prompt
5. Verify connection:
   ```bash
   adb devices
   # Should list your device
   ```

## Building the Project

### Using Android Studio

1. **Sync Project with Gradle Files**:
   - Click **File → Sync Project with Gradle Files**
   - Or click the elephant icon in the toolbar

2. **Build Project**:
   - Click **Build → Make Project** (Ctrl+F9 / Cmd+F9)
   - Or click the hammer icon

3. **Clean Build** (if needed):
   - Click **Build → Clean Project**
   - Then **Build → Rebuild Project**

### Using Command Line

```bash
# Navigate to project directory
cd GithubPR

# Make Gradle wrapper executable (Unix/Linux/Mac)
chmod +x gradlew

# Clean build
./gradlew clean

# Build debug APK
./gradlew assembleDebug

# Build release APK (requires signing configuration)
./gradlew assembleRelease

# Run all checks and build
./gradlew build

# Build and install on connected device
./gradlew installDebug
```

### Build Outputs

After successful build, APKs are located at:
```
app/build/outputs/apk/debug/app-debug.apk
app/build/outputs/apk/release/app-release-unsigned.apk
```

## Running the Application

### From Android Studio

1. Select target device/emulator from device dropdown
2. Click the **Run** button (green triangle) or press `Shift + F10`
3. Wait for app to build, install, and launch

### From Command Line

```bash
# Install and run debug build
./gradlew installDebug

# Launch app (replace with your package name if different)
adb shell am start -n com.testbook.githubpr/.MainActivity

# Or combine install and run
./gradlew installDebug && adb shell am start -n com.testbook.githubpr/.MainActivity
```

### Running on Multiple Devices

```bash
# List connected devices
adb devices

# Install on specific device
adb -s <device_id> install app/build/outputs/apk/debug/app-debug.apk

# Or use Gradle
./gradlew installDebug
# Installs on all connected devices automatically
```

## Development Workflow

### Feature Development Process

1. **Create Feature Branch**
   ```bash
   git checkout -b feature/your-feature-name
   ```

2. **Make Changes**
   - Write code following project conventions
   - Add inline comments for complex logic
   - Update documentation if needed

3. **Build and Test**
   ```bash
   ./gradlew build
   ./gradlew test
   ./gradlew connectedAndroidTest
   ```

4. **Commit Changes**
   ```bash
   git add .
   git commit -m "Add feature: your feature description"
   ```

5. **Push to Remote**
   ```bash
   git push origin feature/your-feature-name
   ```

6. **Create Pull Request**
   - Open PR on GitHub
   - Provide clear description
   - Request code review

### Code Review Checklist

Before submitting a PR, ensure:
- [ ] Code builds successfully
- [ ] No lint errors or warnings
- [ ] Tests pass (when available)
- [ ] Code follows existing style conventions
- [ ] Complex logic has comments
- [ ] No hardcoded strings (use `strings.xml`)
- [ ] No API keys or secrets in code
- [ ] Documentation updated if needed

### Branching Strategy

- `main` - Production-ready code
- `develop` - Integration branch for features
- `feature/*` - New feature development
- `bugfix/*` - Bug fixes
- `hotfix/*` - Critical production fixes

## Testing

### Unit Tests

Currently minimal test coverage. Tests should be added to:

**Location**: `app/src/test/java/com/testbook/githubpr/`

**Example ViewModel Test** (to be implemented):
```kotlin
class InputViewModelTest {

    @Test
    fun `getUser returns user on success`() = runBlocking {
        // Given
        val mockService = mock<GithubService>()
        val expectedUser = User().apply { login = "testuser" }
        whenever(mockService.getUser("testuser"))
            .thenReturn(CompletableDeferred(Response.success(expectedUser)))

        val viewModel = InputViewModel(mockService)

        // When
        val response = viewModel.getUser("testuser")

        // Then
        assertTrue(response.isSuccessful)
        assertEquals("testuser", response.body()?.login)
    }
}
```

**Run Unit Tests**:
```bash
# All unit tests
./gradlew test

# Specific test class
./gradlew test --tests InputViewModelTest

# With coverage
./gradlew testDebugUnitTest jacocoTestReport
```

### Instrumented Tests

**Location**: `app/src/androidTest/java/com/testbook/githubpr/`

**Example Fragment Test** (to be implemented):
```kotlin
@RunWith(AndroidJUnit4::class)
class InputFragmentTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    @Test
    fun testRepositoryListDisplayed() {
        // Launch fragment
        onView(withId(R.id.input_username))
            .perform(typeText("testuser"), closeSoftKeyboard())

        onView(withId(R.id.btn_search))
            .perform(click())

        // Verify repository list is displayed
        onView(withId(R.id.recyclerView))
            .check(matches(isDisplayed()))
    }
}
```

**Run Instrumented Tests**:
```bash
# All instrumented tests
./gradlew connectedAndroidTest

# Specific test class
./gradlew connectedAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=InputFragmentTest
```

### Manual Testing

**Test Scenarios**:

1. **User Search**
   - Valid username → Should display repositories
   - Invalid username → Should show error
   - Empty input → Should show validation error

2. **Repository List**
   - Scroll through list → Should be smooth
   - Tap repository → Should navigate to PR view

3. **Pull Request List**
   - Tap PR → Should open in browser
   - Empty PR list → Should show appropriate message

4. **Network Scenarios**
   - No internet → Should show error
   - Slow connection → Should show loading
   - API rate limit → Should handle gracefully

## Code Style & Conventions

### Kotlin Style Guide

Follow the [official Kotlin style guide](https://kotlinlang.org/docs/coding-conventions.html).

**Key Conventions**:

```kotlin
// Class names: PascalCase
class InputViewModel

// Function names: camelCase
fun getUser(username: String)

// Variables: camelCase
val userName: String
var isLoading: Boolean

// Constants: UPPER_SNAKE_CASE
const val MAX_RETRY_COUNT = 3

// Package names: lowercase
package com.testbook.githubpr.ui.input
```

### Android Conventions

**Resource Naming**:

```xml
<!-- Layouts: type_component_description -->
activity_main.xml
fragment_input.xml
list_item_repo.xml

<!-- IDs: type_description -->
android:id="@+id/tv_username"
android:id="@+id/btn_search"
android:id="@+id/rv_repositories"

<!-- Strings: context_description -->
<string name="input_hint_username">Enter GitHub username</string>
<string name="error_network">Network error occurred</string>
```

**View Type Prefixes**:
- `tv_` - TextView
- `btn_` - Button
- `iv_` - ImageView
- `rv_` - RecyclerView
- `et_` - EditText
- `ll_` - LinearLayout
- `cl_` - ConstraintLayout

### Code Documentation

**KDoc for Public APIs**:

```kotlin
/**
 * Fetches user information from GitHub API.
 *
 * @param username The GitHub username to search for
 * @return Response containing User object or error
 * @throws IOException if network request fails
 */
suspend fun getUser(username: String): Response<User> {
    return githubService.getUser(username).await()
}
```

**Inline Comments**:

```kotlin
// Check if response is successful before processing
if (response.isSuccessful) {
    response.body()?.let { user ->
        // Update UI with user data
        setData(user.repos)
    }
}
```

### Linting

**Run Lint Checks**:
```bash
# Run lint analysis
./gradlew lint

# Generate HTML report
./gradlew lintDebug

# View report at:
# app/build/reports/lint-results-debug.html
```

**Auto-Format Code**:
- Android Studio: **Code → Reformat Code** (Ctrl+Alt+L / Cmd+Alt+L)
- Organize imports: **Code → Optimize Imports** (Ctrl+Alt+O / Cmd+Alt+O)

## Debugging

### Logcat Filtering

**In Android Studio**:
1. Open Logcat panel (bottom toolbar)
2. Filter by package: `com.testbook.githubpr`
3. Filter by log level: Error, Warning, Info, Debug, Verbose

**Command Line**:
```bash
# View all logs for app
adb logcat --pid=$(adb shell pidof -s com.testbook.githubpr)

# Filter by tag
adb logcat -s "InputFragment"

# Clear logs
adb logcat -c
```

### Adding Debug Logs

```kotlin
import android.util.Log

class InputFragment : Fragment() {
    companion object {
        private const val TAG = "InputFragment"
    }

    private fun getUser(username: String) {
        Log.d(TAG, "Fetching user: $username")

        GlobalScope.launch {
            val response = viewModel.getUser(username)

            if (response.isSuccessful) {
                Log.i(TAG, "User fetched successfully: ${response.body()?.login}")
            } else {
                Log.e(TAG, "Failed to fetch user: ${response.code()}")
            }
        }
    }
}
```

### Debugging Network Requests

**Using OkHttp Logging Interceptor**:

1. Add dependency to `app/build.gradle`:
   ```gradle
   implementation 'com.squareup.okhttp3:logging-interceptor:3.12.0'
   ```

2. Configure in `AppModule.kt`:
   ```kotlin
   private fun createOkHttpClient(): OkHttpClient {
       val logging = HttpLoggingInterceptor()
       logging.level = if (BuildConfig.DEBUG) {
           HttpLoggingInterceptor.Level.BODY
       } else {
           HttpLoggingInterceptor.Level.NONE
       }

       return OkHttpClient.Builder()
           .addInterceptor(logging)
           .connectTimeout(10, TimeUnit.SECONDS)
           .build()
   }
   ```

**Using Charles Proxy or Proxyman**:
- Configure proxy in Android emulator
- Inspect all HTTP/HTTPS requests

### Breakpoint Debugging

1. Set breakpoint by clicking left gutter in editor
2. Run app in debug mode: **Run → Debug 'app'** (Shift+F9)
3. When breakpoint hits:
   - **Step Over**: F8
   - **Step Into**: F7
   - **Step Out**: Shift+F8
   - **Resume**: F9
   - **Evaluate Expression**: Alt+F8

## Common Development Tasks

### Adding a New Screen

1. **Create Fragment and ViewModel**:
   ```kotlin
   // ui/newfeature/NewFeatureFragment.kt
   class NewFeatureFragment : Fragment(), Injectable {
       // Implementation
   }

   // ui/newfeature/NewFeatureViewModel.kt
   class NewFeatureViewModel @Inject constructor(
       private val repository: GithubRepository
   ) : ViewModel() {
       // Implementation
   }
   ```

2. **Create Layout**:
   ```xml
   <!-- res/layout/fragment_new_feature.xml -->
   <androidx.constraintlayout.widget.ConstraintLayout>
       <!-- UI components -->
   </androidx.constraintlayout.widget.ConstraintLayout>
   ```

3. **Register in DI**:
   ```kotlin
   // di/FragmentBuildersModule.kt
   @ContributesAndroidInjector
   abstract fun contributeNewFeatureFragment(): NewFeatureFragment

   // di/ViewModelModule.kt
   @Binds
   @IntoMap
   @ViewModelKey(NewFeatureViewModel::class)
   abstract fun bindNewFeatureViewModel(viewModel: NewFeatureViewModel): ViewModel
   ```

4. **Add to Navigation Graph**:
   ```xml
   <!-- res/navigation/nav_graph.xml -->
   <fragment
       android:id="@+id/newFeatureFragment"
       android:name="com.testbook.githubpr.ui.newfeature.NewFeatureFragment"
       tools:layout="@layout/fragment_new_feature" />
   ```

### Adding a New API Endpoint

1. **Add Method to Service**:
   ```kotlin
   // network/GithubService.kt
   interface GithubService {
       @GET("users/{username}/starred")
       fun getStarredRepos(@Path("username") username: String): Deferred<Response<List<Repo>>>
   }
   ```

2. **Update Repository**:
   ```kotlin
   // network/GithubRepository.kt
   class GithubRepository @Inject constructor(
       private val githubService: GithubService
   ) {
       suspend fun getStarredRepos(username: String): Response<List<Repo>> {
           return githubService.getStarredRepos(username).await()
       }
   }
   ```

3. **Call from ViewModel**:
   ```kotlin
   // ViewModel
   suspend fun getStarredRepos(username: String): Response<List<Repo>> {
       return repository.getStarredRepos(username)
   }
   ```

### Updating Dependencies

1. **Check for Updates**:
   - Android Studio: **File → Project Structure → Suggestions**
   - Or use Gradle Versions Plugin

2. **Update Version Numbers**:
   ```gradle
   // app/build.gradle
   dependencies {
       implementation 'androidx.appcompat:appcompat:1.3.0' // Updated
   }
   ```

3. **Sync and Test**:
   ```bash
   ./gradlew clean build
   ./gradlew test
   ```

4. **Check for Breaking Changes**:
   - Read release notes
   - Update code if API changed

## Troubleshooting

### Gradle Sync Issues

**Problem**: "Gradle sync failed"

**Solutions**:
```bash
# Clean and rebuild
./gradlew clean build --refresh-dependencies

# Clear Gradle cache
rm -rf ~/.gradle/caches/

# Invalidate IDE caches
# Android Studio → File → Invalidate Caches / Restart
```

### Build Errors

**Problem**: "Execution failed for task ':app:compileDebugKotlin'"

**Solutions**:
- Check Kotlin plugin version matches `build.gradle`
- Ensure JDK version is compatible
- Clean and rebuild project

**Problem**: "API_KEY not found in BuildConfig"

**Solutions**:
- Verify `local.properties` has `github.api.key`
- Check `app/build.gradle` has correct `buildConfigField`
- Sync Gradle files

### Runtime Issues

**Problem**: App crashes on launch

**Check**:
```bash
# View crash logs
adb logcat --pid=$(adb shell pidof -s com.testbook.githubpr) | grep -E "AndroidRuntime|FATAL"
```

**Common Causes**:
- Dagger dependency injection not configured
- Missing API key
- Network permission not declared

**Problem**: "Unable to resolve host api.github.com"

**Solutions**:
- Check internet connectivity
- Verify `INTERNET` permission in `AndroidManifest.xml`
- Check firewall/proxy settings

### Emulator Issues

**Problem**: Emulator won't start

**Solutions**:
- Enable hardware acceleration (VT-x/AMD-V in BIOS)
- Install Intel HAXM or enable Hyper-V
- Allocate more RAM to emulator (AVD Manager settings)

**Problem**: Slow emulator performance

**Solutions**:
- Use x86/x86_64 system image (faster than ARM)
- Enable hardware acceleration
- Reduce screen resolution
- Disable animations in Developer Options

## Dependencies

### Complete Dependency List

**AndroidX Core**:
```gradle
implementation 'androidx.appcompat:appcompat:1.1.0-alpha02'
implementation 'androidx.core:core-ktx:1.1.0-alpha04'
implementation 'androidx.constraintlayout:constraintlayout:1.1.3'
implementation 'androidx.legacy:legacy-support-v4:1.0.0'
implementation 'androidx.recyclerview:recyclerview:1.1.0-alpha02'
```

**Lifecycle Components**:
```gradle
implementation 'androidx.lifecycle:lifecycle-extensions:2.1.0-alpha02'
implementation 'androidx.lifecycle:lifecycle-viewmodel-ktx:2.0.0'
```

**Navigation Component**:
```gradle
implementation 'android.arch.navigation:navigation-fragment:1.0.0-beta02'
implementation 'android.arch.navigation:navigation-ui-ktx:1.0.0-beta02'
```

**Networking**:
```gradle
implementation 'com.squareup.retrofit2:retrofit:2.5.0'
implementation 'com.squareup.retrofit2:converter-gson:2.5.0'
implementation 'com.jakewharton.retrofit:retrofit2-kotlin-coroutines-adapter:0.9.2'
```

**Dependency Injection**:
```gradle
implementation 'com.google.dagger:dagger:2.16'
implementation 'com.google.dagger:dagger-android:2.16'
implementation 'com.google.dagger:dagger-android-support:2.16'
kapt 'com.google.dagger:dagger-compiler:2.16'
kapt 'com.google.dagger:dagger-android-processor:2.16'
```

**Kotlin**:
```gradle
implementation "org.jetbrains.kotlin:kotlin-stdlib-jdk7:$kotlin_version"
implementation 'org.jetbrains.kotlinx:kotlinx-coroutines-android:1.1.1'
```

**UI/Animation**:
```gradle
implementation 'com.airbnb.android:lottie:3.0.0-beta1'
```

**Testing** (to be added):
```gradle
testImplementation 'junit:junit:4.12'
testImplementation 'org.mockito:mockito-core:2.28.2'
testImplementation 'androidx.arch.core:core-testing:2.0.1'

androidTestImplementation 'androidx.test:runner:1.2.0'
androidTestImplementation 'androidx.test.espresso:espresso-core:3.2.0'
```

### Dependency Update Strategy

**Quarterly Updates**:
- Review all dependencies every 3 months
- Update to stable versions (avoid alpha/beta in production)
- Test thoroughly after updates

**Security Updates**:
- Monitor for security vulnerabilities
- Update immediately when patches available
- Subscribe to security advisories

**Major Version Updates**:
- Read migration guides
- Create feature branch for updates
- Update dependencies incrementally
- Run full test suite

## Release Process

### Signing Configuration

1. **Create Keystore**:
   ```bash
   keytool -genkey -v -keystore release-keystore.jks \
     -alias github-pr-key -keyalg RSA -keysize 2048 \
     -validity 10000
   ```

2. **Configure Signing** in `app/build.gradle`:
   ```gradle
   android {
       signingConfigs {
           release {
               storeFile file("../release-keystore.jks")
               storePassword System.getenv("KEYSTORE_PASSWORD")
               keyAlias "github-pr-key"
               keyPassword System.getenv("KEY_PASSWORD")
           }
       }

       buildTypes {
           release {
               signingConfig signingConfigs.release
               minifyEnabled true
               proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'
           }
       }
   }
   ```

3. **Never Commit Keystore** - Add to `.gitignore`

### Building Release APK

```bash
# Set environment variables
export KEYSTORE_PASSWORD="your_keystore_password"
export KEY_PASSWORD="your_key_password"

# Build release APK
./gradlew assembleRelease

# Output location:
# app/build/outputs/apk/release/app-release.apk
```

### Version Management

**Update Version** in `app/build.gradle`:
```gradle
android {
    defaultConfig {
        versionCode 2      // Increment for each release
        versionName "1.1"  // Semantic versioning
    }
}
```

**Semantic Versioning**:
- MAJOR version: incompatible API changes
- MINOR version: new functionality (backwards compatible)
- PATCH version: bug fixes (backwards compatible)

### Release Checklist

- [ ] Update version code and name
- [ ] Update changelog
- [ ] Run all tests
- [ ] Build release APK
- [ ] Test on multiple devices
- [ ] Verify ProGuard didn't break functionality
- [ ] Create Git tag: `git tag -a v1.1 -m "Version 1.1"`
- [ ] Push tag: `git push origin v1.1`
- [ ] Create GitHub release with APK attached

## Additional Resources

### Documentation
- [Android Developer Guide](https://developer.android.com/guide)
- [Kotlin Documentation](https://kotlinlang.org/docs/home.html)
- [Dagger 2 User Guide](https://dagger.dev/users-guide)
- [Retrofit Documentation](https://square.github.io/retrofit/)

### Tools
- [Android Studio](https://developer.android.com/studio)
- [Gradle Build Tool](https://gradle.org/)
- [GitHub API Docs](https://docs.github.com/en/rest)

### Community
- [Android Development Subreddit](https://reddit.com/r/androiddev)
- [Kotlin Slack](https://kotlinlang.slack.com/)
- [Stack Overflow](https://stackoverflow.com/questions/tagged/android)

---

**Happy Coding! 🚀**

For questions or issues, please open a GitHub issue or contact the maintainers.
