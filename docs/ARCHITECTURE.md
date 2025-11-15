# Architecture Documentation

## Overview

GitHub PR Viewer follows modern Android architecture best practices, implementing a clean separation of concerns through the **MVVM (Model-View-ViewModel)** pattern combined with the **Repository Pattern** and **Dependency Injection**. This document provides an in-depth look at the architectural decisions, patterns, and component interactions.

## Table of Contents

1. [Architectural Principles](#architectural-principles)
2. [Architectural Patterns](#architectural-patterns)
3. [Layer Architecture](#layer-architecture)
4. [Component Details](#component-details)
5. [Data Flow](#data-flow)
6. [Dependency Injection](#dependency-injection)
7. [Navigation Architecture](#navigation-architecture)
8. [Concurrency Model](#concurrency-model)
9. [Design Decisions](#design-decisions)
10. [Future Improvements](#future-improvements)

## Architectural Principles

The application adheres to these core architectural principles:

### 1. Separation of Concerns
- **UI Layer**: Handles presentation and user interactions
- **Domain Layer**: (Lightweight) Contains business logic in ViewModels
- **Data Layer**: Manages data operations and API communication

### 2. Single Responsibility
- Each class has one well-defined responsibility
- Components are focused and maintainable
- Easy to test and extend

### 3. Dependency Inversion
- High-level modules don't depend on low-level modules
- Both depend on abstractions (interfaces)
- Achieved through Dagger 2 dependency injection

### 4. Unidirectional Data Flow
- Data flows in one direction: UI → ViewModel → Repository → API
- Responses flow back: API → Repository → ViewModel → UI
- Predictable state management

### 5. Testability
- Loose coupling enables unit testing
- ViewModels testable without Android framework
- Repository pattern allows mocking API responses

## Architectural Patterns

### MVVM (Model-View-ViewModel)

```
┌─────────────────────────────────────────────────────────────┐
│                         VIEW LAYER                          │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  Fragment (InputFragment, ResultFragment)            │   │
│  │  - Observes ViewModel state                          │   │
│  │  - Renders UI based on data                          │   │
│  │  - Handles user input events                         │   │
│  │  - No business logic                                 │   │
│  └─────────────────────────────────────────────────────┘   │
└──────────────────────────┬──────────────────────────────────┘
                           │
                           ▼
┌─────────────────────────────────────────────────────────────┐
│                      VIEWMODEL LAYER                        │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  ViewModel (InputViewModel, ResultViewModel)         │   │
│  │  - Holds UI state                                    │   │
│  │  - Contains business logic                           │   │
│  │  - Survives configuration changes                    │   │
│  │  - Mediates between View and Repository             │   │
│  └─────────────────────────────────────────────────────┘   │
└──────────────────────────┬──────────────────────────────────┘
                           │
                           ▼
┌─────────────────────────────────────────────────────────────┐
│                       MODEL LAYER                           │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  Repository (GithubRepository)                       │   │
│  │  - Abstract data source                              │   │
│  │  - Coordinates API calls                             │   │
│  │  - Could add caching/persistence                     │   │
│  │                                                       │   │
│  │  Service (GithubService)                             │   │
│  │  - Retrofit API interface                            │   │
│  │  - Defines endpoints                                 │   │
│  │                                                       │   │
│  │  Models (User, Repo, PullRequest)                    │   │
│  │  - Data structures                                   │   │
│  │  - JSON mapping                                      │   │
│  └─────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
```

### Repository Pattern

The Repository Pattern provides a clean API for data access, abstracting the data source:

```kotlin
// Repository acts as a single source of truth
class GithubRepository @Inject constructor(
    private val githubService: GithubService
) {
    // Currently simple pass-through
    // Could be extended for:
    // - Caching
    // - Offline support
    // - Data synchronization
    // - Multiple data sources
}
```

**Benefits**:
- Decouples ViewModels from data source implementation
- Enables swapping data sources (API, database, cache)
- Centralizes data access logic
- Facilitates testing with mock repositories

### Single Activity Architecture

Modern Android applications favor a single Activity with multiple Fragments:

```
MainActivity (Container)
    │
    ├── NavHostFragment
    │       │
    │       ├── InputFragment (Destination 1)
    │       │       - User input
    │       │       - Repository list
    │       │
    │       └── ResultFragment (Destination 2)
    │               - Pull request list
    │               - Detail view
```

**Benefits**:
- Simpler lifecycle management
- Shared UI components (toolbar, bottom nav)
- Type-safe navigation
- Better transition animations
- Reduced memory footprint

## Layer Architecture

### 1. Presentation Layer (`ui/` package)

**Responsibility**: Display data and handle user interactions

**Components**:
- **Fragments**: `InputFragment.kt`, `ResultFragment.kt`
- **ViewModels**: `InputViewModel.kt`, `ResultViewModel.kt`
- **Adapters**: `RepoAdapter.kt`, `ResultAdapter.kt`
- **Layouts**: XML files in `res/layout/`

**Key Characteristics**:
- Fragments are dumb - no business logic
- ViewModels are framework-agnostic
- Adapters handle RecyclerView rendering
- Layouts use ConstraintLayout for responsive design

**Example Fragment Structure**:
```kotlin
class InputFragment : Fragment(), Injectable {
    // Injected by Dagger
    @Inject lateinit var viewModelFactory: ViewModelProvider.Factory

    private lateinit var viewModel: InputViewModel

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        viewModel = ViewModelProviders.of(this, viewModelFactory)
            .get(InputViewModel::class.java)

        // Setup UI, handle events
    }
}
```

### 2. Domain Layer (ViewModel)

**Responsibility**: Business logic and state management

**Components**:
- `InputViewModel.kt`: User and repository fetching logic
- `ResultViewModel.kt`: Pull request fetching logic

**Key Characteristics**:
- Lifecycle-aware (survives configuration changes)
- Holds UI-related data
- Coordinates data operations
- No Android framework dependencies (testable)

**Example ViewModel**:
```kotlin
class InputViewModel @Inject constructor(
    private val githubService: GithubService
) : ViewModel() {

    suspend fun getUser(username: String): Response<User> {
        return githubService.getUser(username).await()
    }

    suspend fun getRepos(username: String): Response<List<Repo>> {
        return githubService.getRepos(username).await()
    }
}
```

### 3. Data Layer (`network/` and `models/` packages)

**Responsibility**: Data access and model definitions

**Components**:

**Network Package**:
- `GithubService.kt`: Retrofit API interface
- `GithubRepository.kt`: Repository implementation

**Models Package**:
- `User.java`: User profile data
- `Repo.java`: Repository information
- `pr/PullRequest.java`: Pull request details
- Supporting models: Owner, Assignee, Label, etc.

**API Service Interface**:
```kotlin
interface GithubService {
    @GET("users/{username}")
    fun getUser(@Path("username") username: String): Deferred<Response<User>>

    @GET("users/{username}/repos")
    fun getRepos(@Path("username") username: String): Deferred<Response<List<Repo>>>

    @GET("repos/{username}/{repo_name}/pulls")
    fun getPullRequests(
        @Path("username") username: String,
        @Path("repo_name") repo_name: String
    ): Deferred<Response<List<PullRequest>>>
}
```

### 4. Dependency Injection Layer (`di/` package)

**Responsibility**: Dependency creation and injection

**Components**:
- `AppComponent.kt`: Dagger application component
- `AppModule.kt`: Provides app-level dependencies
- `ViewModelModule.kt`: ViewModel factory and bindings
- `FragmentBuildersModule.kt`: Fragment injection bindings
- `GithubViewModelFactory.kt`: Custom ViewModel factory
- `AppInjector.kt`: DI initialization logic

## Component Details

### Application Class

**File**: `GithubApplication.kt`

```kotlin
class GithubApplication : Application(), HasActivityInjector {

    @Inject
    lateinit var dispatchingAndroidInjector: DispatchingAndroidInjector<Activity>

    override fun onCreate() {
        super.onCreate()
        AppInjector.init(this)
    }

    override fun activityInjector() = dispatchingAndroidInjector
}
```

**Responsibilities**:
- Initialize Dagger dependency graph
- Provide Activity injector for the application
- Entry point for DI framework

### MainActivity

**File**: `MainActivity.kt`

```kotlin
class MainActivity : DaggerAppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
    }
}
```

**Layout**: `activity_main.xml`
```xml
<fragment
    android:id="@+id/nav_host_fragment"
    android:name="androidx.navigation.fragment.NavHostFragment"
    app:defaultNavHost="true"
    app:navGraph="@navigation/nav_graph" />
```

**Responsibilities**:
- Host NavHostFragment
- Handle system callbacks
- Provide injection context

### InputFragment

**File**: `ui/input/InputFragment.kt`

**Responsibilities**:
1. Capture username input from user
2. Trigger user and repository fetching
3. Display repository list in RecyclerView
4. Handle repository selection
5. Navigate to ResultFragment with arguments

**Key Methods**:
- `getUser(username)`: Fetches user data via ViewModel
- `getRepositories(username)`: Fetches repositories via ViewModel
- `setData(repos)`: Updates RecyclerView adapter
- `openResult(repoName)`: Navigates to pull request screen

**UI State Management**:
- Shows loading animation during API calls
- Displays error state on failure
- Shows repository list on success

### ResultFragment

**File**: `ui/result/ResultFragment.kt`

**Responsibilities**:
1. Receive username and repo_name from navigation args
2. Fetch pull requests for the repository
3. Display pull request list
4. Handle PR selection to open in browser

**Key Methods**:
- `getPullRequests()`: Fetches PR data via ViewModel
- `setData(prs)`: Updates RecyclerView adapter
- `showError()`: Displays error animation
- `openResult(url)`: Opens PR in browser via Intent

### RecyclerView Adapters

**RepoAdapter**: Displays repository list
```kotlin
class RepoAdapter(
    private val listener: InteractionListener
) : RecyclerView.Adapter<RepoAdapter.ViewHolder>() {
    // Binds: name, description, language
    // Click: calls listener.openResult(repo.name)
}
```

**ResultAdapter**: Displays pull request list
```kotlin
class ResultAdapter(
    private val listener: InteractionListener
) : RecyclerView.Adapter<ResultAdapter.ViewHolder>() {
    // Binds: title, body, user info
    // Click: calls listener.openResult(pr.html_url)
}
```

## Data Flow

### Complete Request Flow

```
User Input (Username)
    │
    ▼
InputFragment.getUser()
    │
    ▼
GlobalScope.launch (Coroutine)
    │
    ▼
InputViewModel.getUser(username)
    │
    ▼
GithubService.getUser(username).await()
    │
    ▼
Retrofit HTTP Request
    │
    ▼
GitHub API: GET /users/{username}
    │
    ▼
JSON Response
    │
    ▼
Gson Deserialization → User object
    │
    ▼
Response<User> returned to ViewModel
    │
    ▼
Response<User> returned to Fragment
    │
    ▼
Fragment checks response.isSuccessful
    │
    ├─ Success: getRepositories()
    │
    └─ Failure: Show error message
```

### Repository Fetching Flow

```
InputFragment.getRepositories(username)
    │
    ▼
InputViewModel.getRepos(username)
    │
    ▼
GithubService.getRepos(username).await()
    │
    ▼
GitHub API: GET /users/{username}/repos
    │
    ▼
Response<List<Repo>>
    │
    ▼
Fragment.setData(repos)
    │
    ▼
RepoAdapter.updateData()
    │
    ▼
RecyclerView renders list
```

### Navigation Flow

```
User taps repository in list
    │
    ▼
RepoAdapter.ViewHolder.onClick()
    │
    ▼
InteractionListener.openResult(repoName)
    │
    ▼
InputFragment.openResult(repoName)
    │
    ▼
NavController.navigate()
    │
    ▼
Navigation Component
    │
    ├─ Create ResultFragment
    ├─ Pass arguments (username, repoName)
    ├─ Perform transaction
    └─ Add to back stack
    │
    ▼
ResultFragment created with arguments
    │
    ▼
ResultFragment.getPullRequests()
```

## Dependency Injection

### Dagger 2 Architecture

The app uses Dagger 2 for compile-time dependency injection:

```
┌──────────────────────────────────────────────┐
│           GithubApplication                  │
│                                              │
│  AppInjector.init(this)                     │
└──────────────┬───────────────────────────────┘
               │
               ▼
┌──────────────────────────────────────────────┐
│           AppComponent                       │
│  @Singleton                                  │
│                                              │
│  modules = [                                 │
│    AndroidInjectionModule,                   │
│    AppModule,                                │
│    ActivityBindingModule                     │
│  ]                                           │
└──────────────┬───────────────────────────────┘
               │
               ├────────────────┬──────────────┐
               ▼                ▼              ▼
         ┌─────────┐      ┌──────────┐  ┌─────────────┐
         │AppModule│      │Activity  │  │Fragment     │
         │         │      │Binding   │  │Builders     │
         └─────────┘      └──────────┘  └─────────────┘
               │                │              │
               ▼                ▼              ▼
    Network Dependencies   MainActivity   InputFragment
    - Retrofit                             ResultFragment
    - OkHttpClient
    - GithubService
    - GithubRepository
```

### Component Definitions

**AppComponent.kt**:
```kotlin
@Singleton
@Component(modules = [
    AndroidInjectionModule::class,
    AppModule::class,
    ActivityBindingModule::class
])
interface AppComponent {
    @Component.Builder
    interface Builder {
        @BindsInstance
        fun application(application: Application): Builder
        fun build(): AppComponent
    }

    fun inject(githubApplication: GithubApplication)
}
```

**AppModule.kt**:
```kotlin
@Module(includes = [ViewModelModule::class])
class AppModule {

    @Singleton
    @Provides
    fun provideGithubService(): GithubService {
        return Retrofit.Builder()
            .baseUrl(BuildConfig.API_ENDPOINT)
            .addConverterFactory(GsonConverterFactory.create())
            .addCallAdapterFactory(CoroutineCallAdapterFactory())
            .client(createOkHttpClient())
            .build()
            .create(GithubService::class.java)
    }

    @Singleton
    @Provides
    fun provideGithubRepository(service: GithubService): GithubRepository {
        return GithubRepository(service)
    }
}
```

### ViewModel Factory Pattern

Custom factory for ViewModel creation with Dagger:

```kotlin
@Singleton
class GithubViewModelFactory @Inject constructor(
    private val creators: Map<Class<out ViewModel>, @JvmSuppressWildcards Provider<ViewModel>>
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val creator = creators[modelClass]
            ?: creators.entries.firstOrNull { modelClass.isAssignableFrom(it.key) }?.value
            ?: throw IllegalArgumentException("Unknown model class $modelClass")

        @Suppress("UNCHECKED_CAST")
        return creator.get() as T
    }
}
```

**ViewModelModule.kt**:
```kotlin
@Module
abstract class ViewModelModule {

    @Binds
    @IntoMap
    @ViewModelKey(InputViewModel::class)
    abstract fun bindInputViewModel(viewModel: InputViewModel): ViewModel

    @Binds
    @IntoMap
    @ViewModelKey(ResultViewModel::class)
    abstract fun bindResultViewModel(viewModel: ResultViewModel): ViewModel

    @Binds
    abstract fun bindViewModelFactory(factory: GithubViewModelFactory): ViewModelProvider.Factory
}
```

### Injection Flow

1. **Application Start**: `AppInjector.init()` builds Dagger graph
2. **Activity Creation**: `DaggerAppCompatActivity` gets injected
3. **Fragment Creation**: `AppInjector` intercepts lifecycle callbacks
4. **Fragment Injection**: `AndroidSupportInjection.inject(fragment)`
5. **ViewModel Request**: Factory creates ViewModel with dependencies
6. **Service Injection**: ViewModel receives GithubService via constructor

## Navigation Architecture

### Navigation Graph

**File**: `res/navigation/nav_graph.xml`

```xml
<navigation>
    <fragment
        android:id="@+id/inputFragment"
        android:name="com.testbook.githubpr.ui.input.InputFragment"
        tools:layout="@layout/input_fragment">

        <action
            android:id="@+id/action_inputFragment_to_resultFragment"
            app:destination="@id/resultFragment" />
    </fragment>

    <fragment
        android:id="@+id/resultFragment"
        android:name="com.testbook.githubpr.ui.result.ResultFragment"
        tools:layout="@layout/result_fragment">

        <argument
            android:name="username"
            app:argType="string" />
        <argument
            android:name="repo_name"
            app:argType="string" />
    </fragment>
</navigation>
```

### Type-Safe Navigation

Navigation Component generates type-safe argument classes:

```kotlin
// In InputFragment
fun openResult(repo: String) {
    val action = InputFragmentDirections
        .actionInputFragmentToResultFragment(username, repo)
    findNavController().navigate(action)
}

// In ResultFragment
override fun onActivityCreated(savedInstanceState: Bundle?) {
    val args = ResultFragmentArgs.fromBundle(arguments!!)
    val username = args.username
    val repoName = args.repoName
}
```

### Back Stack Management

- Navigation Component handles back stack automatically
- Pressing back from ResultFragment returns to InputFragment
- MainActivity hosts navigation, manages system back button

## Concurrency Model

### Kotlin Coroutines

The app uses Kotlin Coroutines for asynchronous operations:

**Retrofit Integration**:
```kotlin
interface GithubService {
    @GET("users/{username}")
    fun getUser(@Path("username") username: String): Deferred<Response<User>>
}
```

**ViewModel Usage**:
```kotlin
suspend fun getUser(username: String): Response<User> {
    return githubService.getUser(username).await()
}
```

**Fragment Execution**:
```kotlin
private fun getUser(username: String) {
    GlobalScope.launch(Dispatchers.Main) {
        val response = viewModel.getUser(username)
        if (response.isSuccessful) {
            // Update UI on main thread
        }
    }
}
```

### Threading Strategy

- **Main Thread**: UI updates and user interactions
- **IO Thread**: Network requests (handled by Retrofit/OkHttp)
- **Default Thread**: Not currently used
- **Main Dispatcher**: Coroutines resume on main thread for UI updates

### Current Limitations

1. **GlobalScope Usage**: Should use `viewModelScope` or `lifecycleScope`
2. **No Cancellation**: Requests continue even if Fragment is destroyed
3. **No Error Recovery**: Basic try-catch, no retry logic
4. **No Loading States**: Could use sealed classes for states

## Design Decisions

### Why MVVM?

**Rationale**:
- **Testability**: ViewModels are framework-independent
- **Lifecycle Awareness**: Survives configuration changes
- **Separation**: Clear boundaries between UI and logic
- **Android Standard**: Recommended by Google

**Alternatives Considered**:
- MVP: More boilerplate, tight coupling
- MVI: Overkill for this simple app

### Why Dagger 2?

**Rationale**:
- **Compile-Time Safety**: Errors caught at build time
- **Performance**: No reflection at runtime
- **Scalability**: Handles complex dependency graphs
- **Android Support**: First-class Android integration

**Alternatives Considered**:
- Koin: Simpler but runtime resolution
- Hilt: Not available at project inception
- Manual DI: Not maintainable at scale

### Why Single Activity?

**Rationale**:
- **Modern Standard**: Recommended architecture
- **Simpler Lifecycle**: One Activity lifecycle to manage
- **Shared UI**: Easier to share toolbar, navigation
- **Better Transitions**: Smooth fragment animations

**Alternatives Considered**:
- Multiple Activities: More complex, separate back stacks

### Why Repository Pattern?

**Rationale**:
- **Abstraction**: Decouples data source from ViewModels
- **Future-Proof**: Easy to add caching, Room database
- **Testability**: Mock repository for ViewModel tests
- **Single Source**: Centralized data access

**Current State**: Lightweight (just wraps service)
**Future**: Can add caching, offline support, data synchronization

### Why Kotlin Coroutines?

**Rationale**:
- **Structured Concurrency**: Easier to reason about async code
- **Lightweight**: Less overhead than RxJava
- **Native Support**: First-class Kotlin support
- **Readable**: Sequential code for async operations

**Alternatives Considered**:
- RxJava: More complex, steeper learning curve
- Callbacks: Callback hell, hard to maintain
- AsyncTask: Deprecated, not lifecycle-aware

## Future Improvements

### Short-Term

1. **Migrate to ViewModelScope**
   - Replace `GlobalScope.launch` with `viewModelScope.launch`
   - Automatic cancellation when ViewModel is cleared
   - Safer lifecycle management

2. **Add LiveData**
   - Reactive UI updates
   - Lifecycle-aware data observation
   - Eliminate manual UI updates

3. **Enhance Repository**
   - Add Room database for caching
   - Implement offline-first strategy
   - Network + cache coordination

4. **Error Handling**
   - Sealed classes for states (Loading, Success, Error)
   - Detailed error messages
   - Retry mechanisms

### Medium-Term

1. **Add Use Cases**
   - Introduce domain layer between ViewModel and Repository
   - Single Responsibility for business logic
   - Better testability

2. **Pagination**
   - Implement Paging 3 library
   - Lazy loading for large lists
   - Better performance

3. **State Management**
   - Implement MVI pattern for complex flows
   - Unidirectional data flow
   - Predictable state transitions

4. **Testing**
   - Unit tests for ViewModels
   - Integration tests for Repository
   - UI tests with Espresso

### Long-Term

1. **Migrate to Hilt**
   - Simpler DI setup
   - Reduced boilerplate
   - Better IDE support

2. **Jetpack Compose**
   - Modern declarative UI
   - Less XML layouts
   - Better performance

3. **Modularization**
   - Feature modules
   - Dynamic feature delivery
   - Improved build times

4. **Kotlin Multiplatform**
   - Shared business logic
   - iOS and Android from one codebase

## Conclusion

This architecture provides a solid foundation for a maintainable, testable Android application. While there are areas for improvement (particularly around coroutine scope management and state handling), the core patterns are well-established and follow Android best practices.

The separation of concerns through MVVM, the type-safety of Dagger 2, and the modern navigation architecture create a codebase that is:
- **Easy to understand**: Clear layer boundaries
- **Easy to test**: Decoupled components
- **Easy to extend**: New features fit naturally
- **Easy to maintain**: Consistent patterns throughout

As the app grows, the architecture can evolve to incorporate more advanced patterns while maintaining these core principles.
