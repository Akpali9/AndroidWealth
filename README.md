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
