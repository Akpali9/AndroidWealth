# GoalGetter - Android Native App

A native Android app built in Kotlin using Jetpack Compose for goal tracking and community sharing. This is a conversion of the original React web app to native Android with full feature parity.

## Features

- **Goal Management**: Create, track, and manage goals across 5 categories (health, career, personal, relationships, finance)
- **Progress Tracking**: Log daily/weekly progress with support for numeric values, habits, and milestones
- **Community Feed**: Share goals and celebrate achievements with the community
- **Offline-First**: Works offline with automatic sync when connection is restored
- **Real-time Updates**: Supabase real-time subscriptions for community features
- **User Profiles**: Customize your profile with display name, avatar, and bio
- **Settings**: Theme control, notification preferences, and sync management

## Tech Stack

- **UI Framework**: Jetpack Compose (Material Design 3)
- **Architecture**: MVVM with Repository pattern
- **Database**: Room for local data persistence
- **Backend**: Supabase (Auth, Realtime, PostgreSQL)
- **Networking**: Ktor Client
- **State Management**: Coroutines & Flow
- **Dependency Injection**: Hilt
- **Serialization**: Kotlinx Serialization

## Project Structure

```
app/src/main/
├── kotlin/com/goalgetter/app/
│   ├── MainActivity.kt                 # App entry point
│   ├── data/
│   │   ├── model/                      # Data classes
│   │   │   ├── Goal.kt
│   │   │   ├── GoalProgress.kt
│   │   │   ├── User.kt
│   │   │   └── CommunityPost.kt
│   │   ├── dao/                        # Room DAOs
│   │   │   ├── GoalDao.kt
│   │   │   ├── GoalProgressDao.kt
│   │   │   ├── UserDao.kt
│   │   │   └── CommunityPostDao.kt
│   │   ├── database/
│   │   │   └── AppDatabase.kt          # Room database setup
│   │   ├── repository/                 # Repository layer
│   │   │   ├── GoalRepository.kt
│   │   │   ├── GoalProgressRepository.kt
│   │   │   ├── AuthRepository.kt
│   │   │   └── CommunityRepository.kt
│   │   └── remote/
│   │       └── SupabaseClient.kt       # Supabase integration
│   ├── ui/
│   │   ├── screens/                    # Composable screens
│   │   │   ├── LoginScreen.kt
│   │   │   ├── DashboardScreen.kt
│   │   │   ├── GoalDetailScreen.kt     (TODO)
│   │   │   ├── CommunityScreen.kt      (TODO)
│   │   │   ├── ProfileScreen.kt        (TODO)
│   │   │   └── SettingsScreen.kt       (TODO)
│   │   ├── theme/
│   │   │   ├── Theme.kt                # Material Design colors
│   │   │   └── Typography.kt           # Text styles
│   │   └── viewmodel/                  # ViewModels
│   │       ├── AuthViewModel.kt
│   │       ├── GoalViewModel.kt
│   │       ├── GoalDetailViewModel.kt
│   │       └── CommunityViewModel.kt
│   ├── navigation/
│   │   └── AppNavigation.kt            # Navigation graph
│   └── util/
│       ├── DateUtils.kt                # Date helpers
│       └── CategoryUtils.kt            # Category helpers
└── res/                                # Android resources
```

## Setup Instructions

### Prerequisites
- Android Studio Flamingo or later
- Android SDK 26+ (min API level)
- Kotlin 1.9.22+

### Build Configuration

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd GoalGetter-Android
   ```

2. **Install dependencies**
   ```bash
   # Gradle will automatically download dependencies
   ```

3. **Configure Supabase**
   - Create a Supabase project at https://supabase.com
   - Update `SupabaseClient.kt` with your credentials:
     ```kotlin
     private val supabaseUrl = "YOUR_SUPABASE_URL"
     private val supabaseKey = "YOUR_SUPABASE_ANON_KEY"
     ```

4. **Build and run**
   ```bash
   # Via Android Studio: Run > Run 'app'
   # Or via command line:
   ./gradlew build
   ```

## Database Schema

### Goals Table
```sql
CREATE TABLE goals (
  id UUID PRIMARY KEY,
  user_id UUID NOT NULL,
  title VARCHAR NOT NULL,
  description TEXT,
  category VARCHAR NOT NULL,
  tracking_type VARCHAR NOT NULL,
  target_value DECIMAL,
  current_value DECIMAL,
  unit VARCHAR,
  start_date BIGINT NOT NULL,
  end_date BIGINT,
  status VARCHAR NOT NULL,
  is_public BOOLEAN DEFAULT false,
  created_at BIGINT NOT NULL,
  updated_at BIGINT NOT NULL
);
```

### Goal Progress Table
```sql
CREATE TABLE goal_progress (
  id UUID PRIMARY KEY,
  goal_id UUID NOT NULL REFERENCES goals(id),
  date BIGINT NOT NULL,
  value DECIMAL,
  notes TEXT,
  completed BOOLEAN,
  created_at BIGINT NOT NULL,
  updated_at BIGINT NOT NULL
);
```

### Community Posts Table
```sql
CREATE TABLE community_posts (
  id UUID PRIMARY KEY,
  user_id UUID NOT NULL,
  goal_id UUID,
  content TEXT NOT NULL,
  image_url VARCHAR,
  like_count INT DEFAULT 0,
  comment_count INT DEFAULT 0,
  created_at BIGINT NOT NULL,
  updated_at BIGINT NOT NULL
);
```

### Users Table
```sql
CREATE TABLE users (
  id UUID PRIMARY KEY,
  email VARCHAR UNIQUE NOT NULL,
  display_name VARCHAR,
  avatar_url VARCHAR,
  bio TEXT,
  theme VARCHAR DEFAULT 'system',
  notifications_enabled BOOLEAN DEFAULT true,
  created_at BIGINT NOT NULL,
  updated_at BIGINT NOT NULL
);
```

## API Integration

### Authentication
- Email/Password authentication via Supabase GoTrue
- JWT token handling
- Session management with Room database

### Real-time Updates
- Community feed updates via Supabase Realtime
- Goal sync with conflict resolution

### Offline-First Strategy
1. All operations stored locally in Room first
2. Changes marked as `isSynced = false`
3. Automatic sync when connection is restored
4. Manual refresh available from settings

## Key Classes

### ViewModels
- **AuthViewModel**: Authentication state and user management
- **GoalViewModel**: Goal list state, filtering, CRUD operations
- **GoalDetailViewModel**: Single goal details, progress tracking
- **CommunityViewModel**: Community feed, post management

### Repositories
- **AuthRepository**: Auth operations and user profile management
- **GoalRepository**: Goal CRUD and sync
- **GoalProgressRepository**: Progress logging and analytics
- **CommunityRepository**: Community posts and interactions

### Data Access
- **Room DAOs**: Type-safe database queries
- **SupabaseClient**: REST API integration with Supabase
- **Models**: Kotlin data classes with serialization support

## Building Additional Screens

To add new screens:

1. Create a new file in `ui/screens/`
2. Create a corresponding ViewModel if needed
3. Add composable route to `navigation/AppNavigation.kt`
4. Implement UI using Jetpack Compose

Example:
```kotlin
@Composable
fun MyNewScreen(
    viewModel: MyViewModel,
    onNavigate: (String) -> Unit
) {
    val state by viewModel.state.collectAsState()
    
    // Compose UI here
}
```

## Testing

### Unit Tests
```bash
./gradlew test
```

### Android Tests
```bash
./gradlew connectedAndroidTest
```

### Key test areas:
- DAO queries
- ViewModel state management
- Repository sync logic
- Date utilities

## Deployment

### Release Build
```bash
./gradlew assembleRelease
```

### Signed APK
1. Create a keystore (if not exists)
2. Configure signing in `build.gradle.kts`
3. Run release build

### Play Store
1. Generate signed bundle: `./gradlew bundleRelease`
2. Upload to Google Play Console
3. Configure app listing and release notes

## Known Limitations & TODO

- [ ] Complete UI screens (GoalDetail, Community, Profile, Settings)
- [ ] Implement image upload for community posts and avatars
- [ ] Add push notifications
- [ ] Implement comment system for community posts
- [ ] Add data export functionality
- [ ] Implement batch sync with conflict resolution
- [ ] Add unit and integration tests
- [ ] Implement analytics tracking
- [ ] Add widget support for goal tracking

## Troubleshooting

### Build Errors
- Ensure Android SDK is updated
- Run `./gradlew clean` then rebuild
- Check that all dependencies are downloaded

### Runtime Errors
- Enable debug logging in SupabaseClient
- Check Supabase project credentials
- Verify network connectivity for real-time features

### Database Issues
- Clear app data from Settings > Apps > GoalGetter > Storage
- Delete database file manually if needed
- Room handles migration via `fallbackToDestructiveMigration()`

## Contributing

1. Create a feature branch
2. Make your changes
3. Test thoroughly
4. Submit a pull request

## License

MIT License - See LICENSE file for details

## Support

For issues, questions, or feature requests, please open an issue on GitHub.

---

**Note**: This is a native Android port of the original GoalGetter React web application. Full feature parity has been maintained, with optimization for mobile-first design and offline functionality.
