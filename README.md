# GitHub PR Viewer

An Android mobile application for browsing GitHub user repositories and their pull requests. Built with Kotlin, this app provides a clean and simple interface to explore any GitHub user's public repositories and view detailed pull request information.

## Overview

GitHub PR Viewer allows users to:
- Search for GitHub users by username
- View all public repositories for a user
- Browse pull requests for any repository
- Open pull requests directly in the browser for detailed review

## Features

### Core Functionality
- **User Search**: Enter a GitHub username to retrieve user profile information
- **Repository Listing**: Display all public repositories with key details:
  - Repository name
  - Description
  - Primary programming language
- **Pull Request Viewing**: Browse all pull requests for a selected repository with:
  - PR title and description
  - Author information
  - Status and metadata
- **Deep Linking**: Tap any pull request to open it in your default browser
- **Loading States**: Smooth animated loading indicators using Lottie
- **Error Handling**: User-friendly error messages when data is unavailable

### Technical Highlights
- Modern Android architecture (MVVM pattern)
- Dependency Injection with Dagger 2
- Kotlin Coroutines for asynchronous operations
- Type-safe navigation with Android Navigation Component
- Reactive UI updates
- Clean separation of concerns

## Screenshots

*Note: Screenshots can be added to showcase the app's UI*

## Prerequisites

### Development Environment
- **Android Studio**: Arctic Fox (2020.3.1) or higher recommended
- **JDK**: Java Development Kit 8 or higher
- **Gradle**: 3.3.0+ (included via wrapper)
- **Kotlin**: 1.3.11+

### Device Requirements
- **Minimum SDK**: Android 6.0 (API level 23)
- **Target SDK**: Android 9.0 (API level 28)
- **Permissions**: Internet access (automatically granted)

### API Requirements
- GitHub Personal Access Token (for API authentication)
- Internet connection for API calls

## Installation

### Clone the Repository

```bash
git clone https://github.com/yourusername/GithubPR.git
cd GithubPR
```

### Configure API Key

**Important**: This app requires a GitHub Personal Access Token to make API calls.

1. Generate a token at [GitHub Settings > Developer Settings > Personal Access Tokens](https://github.com/settings/tokens)
2. Grant the following permissions:
   - `public_repo` (for public repository access)
   - `read:user` (for user profile information)

3. Add your token to `app/build.gradle`:

```gradle
android {
    defaultConfig {
        // Replace with your token
        buildConfigField "String", "API_KEY", "\"your_github_token_here\""
    }
}
```

**Security Note**: Never commit your API key to version control. Consider using `local.properties` or environment variables for production.

### Build and Run

#### Using Android Studio:
1. Open the project in Android Studio
2. Wait for Gradle sync to complete
3. Connect an Android device or start an emulator
4. Click the "Run" button or press `Shift + F10`

#### Using Command Line:

```bash
# Build debug APK
./gradlew assembleDebug

# Install on connected device
./gradlew installDebug

# Build and install in one step
./gradlew build installDebug
```

## Usage

### Basic Workflow

1. **Launch the app** on your Android device
2. **Enter a GitHub username** in the input field (e.g., "torvalds", "google", "facebook")
3. **Tap the search button** to fetch repositories
4. **Browse the repository list** - scroll through all public repositories
5. **Select a repository** to view its pull requests
6. **Tap a pull request** to open it in your browser for detailed review

### Example Usage

```
Step 1: Enter "microsoft"
Step 2: See repositories like "vscode", "TypeScript", "terminal"
Step 3: Tap "vscode"
Step 4: View all open and closed pull requests
Step 5: Tap any PR to open in GitHub web interface
```

## Configuration

### Build Configuration

The app uses `BuildConfig` for compile-time configuration:

```gradle
buildConfigField "String", "API_ENDPOINT", "\"https://api.github.com/\""
buildConfigField "String", "API_KEY", "\"your_token_here\""
```

### Network Configuration

- **Base URL**: `https://api.github.com/`
- **Timeout**: 10 seconds for all requests
- **JSON Parsing**: Gson converter

### ProGuard/R8

ProGuard rules are included for release builds to:
- Minify code and reduce APK size
- Obfuscate sensitive logic
- Remove unused code

## Project Structure

```
app/
├── src/main/
│   ├── java/com/testbook/githubpr/
│   │   ├── GithubApplication.kt          # Application entry point
│   │   ├── MainActivity.kt                # Single Activity host
│   │   ├── di/                            # Dependency Injection
│   │   │   ├── AppComponent.kt           # Dagger component
│   │   │   ├── AppModule.kt              # App-level dependencies
│   │   │   ├── ViewModelModule.kt        # ViewModel bindings
│   │   │   └── ...
│   │   ├── models/                        # Data models
│   │   │   ├── User.java                 # User model
│   │   │   ├── Repo.java                 # Repository model
│   │   │   ├── pr/                       # Pull request models
│   │   │   └── ...
│   │   ├── network/                       # API layer
│   │   │   ├── GithubService.kt          # Retrofit interface
│   │   │   └── GithubRepository.kt       # Repository pattern
│   │   └── ui/                            # UI components
│   │       ├── input/                    # User input screen
│   │       │   ├── InputFragment.kt
│   │       │   ├── InputViewModel.kt
│   │       │   └── RepoAdapter.kt
│   │       └── result/                   # Pull request screen
│   │           ├── ResultFragment.kt
│   │           ├── ResultViewModel.kt
│   │           └── ResultAdapter.kt
│   ├── res/                               # Resources
│   │   ├── layout/                       # XML layouts
│   │   ├── navigation/                   # Navigation graph
│   │   ├── raw/                          # Lottie animations
│   │   └── values/                       # Strings, colors, styles
│   └── AndroidManifest.xml               # App configuration
└── build.gradle                           # Module build config
```

For detailed architecture documentation, see [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## Architecture

This app follows modern Android architecture best practices:

- **MVVM Pattern**: Model-View-ViewModel for separation of concerns
- **Repository Pattern**: Abstraction layer for data access
- **Dependency Injection**: Dagger 2 for compile-time dependency resolution
- **Single Activity**: Navigation Component with Fragment-based navigation
- **Coroutines**: Structured concurrency for asynchronous operations

### Data Flow

```
Fragment → ViewModel → Repository → API Service → GitHub REST API
                                                            ↓
Fragment ← ViewModel ← Repository ← Response Handling ← JSON Data
```

## Dependencies

### Core Android Libraries
- **AndroidX AppCompat**: Modern UI components
- **ConstraintLayout**: Flexible responsive layouts
- **RecyclerView**: Efficient list rendering
- **Navigation Component**: Type-safe fragment navigation
- **Lifecycle & ViewModel**: Architecture components

### Networking
- **Retrofit 2**: HTTP client for REST API
- **Gson**: JSON serialization/deserialization
- **OkHttp**: HTTP client (via Retrofit)

### Dependency Injection
- **Dagger 2**: Compile-time DI framework
- **Dagger Android Support**: Fragment/Activity injection

### Concurrency
- **Kotlin Coroutines**: Asynchronous programming

### UI/UX
- **Lottie**: Animation library for loading states

For a complete list of dependencies with versions, see [docs/DEVELOPMENT.md](docs/DEVELOPMENT.md).

## Development

### Code Style
- **Language**: Kotlin with Java interop
- **Formatting**: Android Studio default Kotlin style
- **Naming**: camelCase for variables, PascalCase for classes
- **Architecture**: MVVM with clear layer separation

### Adding New Features

1. **Create necessary models** in `models/` package
2. **Add API endpoints** to `GithubService.kt`
3. **Update repository** if needed in `GithubRepository.kt`
4. **Create ViewModel** for business logic
5. **Build Fragment UI** with layout XML
6. **Register in DI** modules (ViewModelModule, FragmentBuildersModule)
7. **Update navigation graph** if adding new screens

### Running Tests

```bash
# Run unit tests
./gradlew test

# Run instrumented tests
./gradlew connectedAndroidTest
```

*Note: Test suites are currently minimal and should be expanded.*

## Contributing

Contributions are welcome! Please follow these guidelines:

1. **Fork the repository**
2. **Create a feature branch**: `git checkout -b feature/amazing-feature`
3. **Make your changes** following the existing code style
4. **Test thoroughly** on multiple devices/API levels
5. **Commit your changes**: `git commit -m 'Add amazing feature'`
6. **Push to the branch**: `git push origin feature/amazing-feature`
7. **Open a Pull Request** with a clear description

### Code Review Checklist
- [ ] Code follows existing architecture patterns
- [ ] No hardcoded strings (use `strings.xml`)
- [ ] Proper error handling implemented
- [ ] UI tested on different screen sizes
- [ ] No API keys committed to repository
- [ ] Documentation updated if needed

## Known Issues & Limitations

1. **API Rate Limiting**: GitHub API has rate limits (60 requests/hour unauthenticated, 5000/hour authenticated)
2. **No Offline Support**: Requires internet connection; no local caching
3. **GlobalScope Usage**: Coroutines use GlobalScope (should migrate to proper lifecycle scopes)
4. **No Pagination**: Large repository lists may cause performance issues
5. **Limited Error Messages**: Generic error handling without detailed feedback
6. **Outdated Dependencies**: Some libraries are from 2019 and should be updated

## Roadmap

Future enhancements under consideration:

- [ ] Repository caching with Room database
- [ ] Pull request filtering and sorting
- [ ] Dark mode support
- [ ] Search history
- [ ] Favorite repositories
- [ ] Offline mode
- [ ] Pull request diff viewing
- [ ] Comment viewing and interaction
- [ ] Repository statistics and insights
- [ ] Migrate to Jetpack Compose for UI
- [ ] Add comprehensive test coverage

## Troubleshooting

### Common Issues

**Problem**: Build fails with "API_KEY not found"
```
Solution: Ensure you've added your GitHub token to app/build.gradle
```

**Problem**: Empty repository list
```
Possible causes:
- Invalid username
- User has no public repositories
- API rate limit exceeded
- Network connectivity issues
```

**Problem**: "Unable to resolve dependency" errors
```
Solution:
1. File > Invalidate Caches / Restart
2. ./gradlew clean build
3. Check internet connection
```

**Problem**: App crashes on device
```
Solution: Check minimum SDK requirements (API 23+)
```

## Technology Stack

- **Language**: Kotlin 1.3.11, Java 8
- **Build System**: Gradle 3.3.0
- **UI Framework**: Android SDK 28, AndroidX
- **Architecture**: MVVM + Repository Pattern
- **Dependency Injection**: Dagger 2.16
- **Networking**: Retrofit 2.5.0 + OkHttp
- **Async**: Kotlin Coroutines 1.1.1
- **Navigation**: Android Navigation Component 1.0.0-beta02
- **Animation**: Lottie 3.0.0-beta1

## API Reference

This app uses the [GitHub REST API v3](https://docs.github.com/en/rest).

### Endpoints Used

```
GET /users/{username}                    # Get user information
GET /users/{username}/repos              # List user repositories
GET /repos/{username}/{repo}/pulls       # List pull requests
```

### Authentication

All requests include an API token in the request headers for authentication and higher rate limits.

## License

*Note: Please add appropriate license information for your project*

```
[Your License Choice - e.g., MIT, Apache 2.0, etc.]
```

## Acknowledgments

- **GitHub API**: For providing comprehensive REST API access
- **Square**: For Retrofit and OkHttp libraries
- **Google**: For Android Architecture Components and Dagger
- **Airbnb**: For the Lottie animation library

## Contact & Support

For questions, issues, or contributions:
- **Issues**: [GitHub Issues](https://github.com/yourusername/GithubPR/issues)
- **Discussions**: [GitHub Discussions](https://github.com/yourusername/GithubPR/discussions)

---

**Built with ❤️ using Kotlin and modern Android architecture**
