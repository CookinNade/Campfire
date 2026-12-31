# Campfire

Where Shared Interests Spark Meaningful Connections.

A Java Swing desktop application for an object-oriented programming project. Keep the code simple enough for a student to read and explain.

## Constraints

- Java only (JDK 17+) with Swing. No external libraries.
- No database. Store all data in text files in `data/`.
- Provide `run.bat` that compiles all packages into `out/` and starts the app on Windows.

## Features

1. Register and log in with username and password.
2. View and update profile: full name, bio and picture.
3. Select interests from a predefined list.
4. Browse communities by interest category.
5. Join and leave communities.
6. Create text posts in joined communities.
7. See a feed of posts from joined communities, newest first.
8. Like (and unlike) and comment on posts.
9. Search users by username.
10. Create a community with name, description and category. The creator joins it.

## Mandatory requirements

| Requirement | Where it must appear |
|---|---|
| Classes, objects, constructors | All model classes. Overload constructors for new and loaded objects |
| Encapsulation, access specifiers | Private fields with getters and setters; protected members for subclasses; public API |
| Packages | `campfire.app`, `.ui`, `.model`, `.service`, `.storage`, `.exception` |
| Inheritance | `Entity` to `User`, `Community`, `Content`; `Content` to `Post`, `Comment` |
| Abstract class | `Entity`, `Content`, `BasePanel` |
| Interface | `Likeable`, `Runnable` |
| Method overriding | `toRecord`, `getDisplayText`, `refresh`, `paintComponent` |
| Method overloading | `getCommunities`, `showError`, constructors |
| Polymorphism | `MainFrame` calls `refresh()` on a `List<BasePanel>`; records saved through `Entity.toRecord()` |
| Static members | ID counter in `Entity`, `PasswordUtil` methods, interest list constant |
| Object relationships | Association, aggregation and composition as in the UML |
| Exception handling | Custom exceptions below |
| File I/O | `DataStore` |
| Strings and wrapper classes | `split`, `trim`, `equalsIgnoreCase`, `StringBuilder`, `Integer.parseInt` |
| Collections | `ArrayList`, `HashMap`, `HashSet`, `Comparator` |
| Multithreading | `AutoSaver` thread |
| Graphics with Swing | Swing screens, plus a campfire logo drawn in `LogoPanel.paintComponent` |

## Packages

- `campfire.app`: Main
- `campfire.ui`: MainFrame, BasePanel, LoginPanel, FeedPanel, CommunityPanel, ProfilePanel, SearchPanel, LogoPanel
- `campfire.model`: Entity, User, Community, Content, Post, Comment, Likeable
- `campfire.service`: CampfireService, AutoSaver, PasswordUtil
- `campfire.storage`: DataStore
- `campfire.exception`: CampfireException, InvalidInputException, AuthenticationException, StorageException

## UML class diagrams

Follow this design. Constructors, getters, setters and private helpers are not all shown. Ask me before adding classes.

### Model and exceptions

```mermaid
classDiagram
    class Entity {
        <<abstract>>
        -int id
        -int nextId$
        +getId() int
        +toRecord()* String
        +getDisplayText()* String
    }
    class Likeable {
        <<interface>>
        +toggleLike(username) void
        +getLikeCount() int
    }
    class User {
        -String username
        -String passwordHash
        -String fullName
        -String bio
        -String picturePath
        -Set~String~ interests
    }
    class Community {
        -String name
        -String description
        -String category
        -Set~String~ members
        +addMember(username) void
        +removeMember(username) void
        +hasMember(username) boolean
    }
    class Content {
        <<abstract>>
        #String author
        #String text
        #LocalDateTime createdAt
    }
    class Post {
        -int communityId
        -Set~String~ likes
        -List~Comment~ comments
        +addComment(comment) void
    }
    class Comment {
        -int postId
    }

    Entity <|-- User
    Entity <|-- Community
    Entity <|-- Content
    Content <|-- Post
    Content <|-- Comment
    Likeable <|.. Post
    Community "1" -- "*" Post
    Post "1" *-- "*" Comment
    User "*" -- "*" Community : joins
    Exception <|-- CampfireException
    CampfireException <|-- InvalidInputException
    CampfireException <|-- AuthenticationException
    CampfireException <|-- StorageException
```

### UI, service and storage

```mermaid
classDiagram
    class Main {
        +main(String[] args)$ void
    }
    class MainFrame {
        -List~BasePanel~ panels
        +showLogin() void
        +showHome() void
    }
    class BasePanel {
        <<abstract>>
        #CampfireService service
        +refresh()* void
        #showError(String message) void
        #showError(Exception e) void
    }
    class LogoPanel {
        #paintComponent(Graphics g) void
    }
    class CampfireService {
        -Map users
        -List~Community~ communities
        -List~Post~ posts
        -User currentUser
        +register(username, password) void
        +login(username, password) void
        +logout() void
        +updateProfile(fullName, bio, picture, interests) void
        +getCommunities() List~Community~
        +getCommunities(category) List~Community~
        +createCommunity(name, description, category) void
        +joinCommunity(community) void
        +leaveCommunity(community) void
        +createPost(community, text) void
        +getFeed() List~Post~
        +toggleLike(post) void
        +addComment(post, text) void
        +searchUsers(query) List~User~
        +loadAll() void
        +saveAll() void
    }
    class PasswordUtil {
        +hash(password)$ String
        +verify(password, stored)$ boolean
    }
    class AutoSaver {
        -CampfireService service
        +run() void
    }
    class DataStore {
        -Path folder
        +loadUsers() List~User~
        +saveUsers(users) void
        +loadCommunities() List~Community~
        +saveCommunities(list) void
        +loadPosts() List~Post~
        +savePosts(posts) void
    }
    class Runnable {
        <<interface>>
        +run() void
    }

    JFrame <|-- MainFrame
    JPanel <|-- BasePanel
    JPanel <|-- LogoPanel
    BasePanel <|-- LoginPanel
    BasePanel <|-- FeedPanel
    BasePanel <|-- CommunityPanel
    BasePanel <|-- ProfilePanel
    BasePanel <|-- SearchPanel
    Main ..> MainFrame
    MainFrame o-- "*" BasePanel
    LoginPanel *-- LogoPanel
    BasePanel --> CampfireService
    CampfireService --> DataStore
    CampfireService ..> PasswordUtil
    Runnable <|.. AutoSaver
    AutoSaver --> CampfireService
    Main ..> AutoSaver
```

## Saving and loading

- Load all data at startup. Save all data when the window closes.
- `AutoSaver` also saves every 30 seconds in a background thread. `saveAll` and every method that changes data are `synchronized`.
- Update the Swing UI only on the Event Dispatch Thread.
- Files: `users.txt`, `communities.txt`, `posts.txt`, `comments.txt`. One record per line, fields separated by `|`, each field Base64-encoded.
- Write to a temporary file, then replace the original.
- After loading, set the ID counter above the highest saved ID.
- Copy profile pictures into `data/pictures/`.
- Create missing files on first run.

## Errors: the program must never crash on wrong input

- Services throw `InvalidInputException` for empty, too long, duplicate or not permitted input, and `AuthenticationException` for a failed login.
- `DataStore` wraps `IOException` in `StorageException`.
- The UI catches these and shows a readable message dialog.
- Skip and report a damaged line in a data file instead of stopping.
- If loading fails, warn the user and do not overwrite the files.
- Add a default uncaught exception handler as a last safety net.
- Never save plain passwords. Use salted PBKDF2.
- Usernames use letters, digits and underscores only. Usernames and community names are unique, ignoring case.

## How to work

1. Build in this order: exceptions and model, storage, service, UI, auto-save.
2. Compile and test after each stage. Check that data survives a restart.
3. Test wrong input: empty fields, duplicates, wrong password, very long text, `|` and line breaks, damaged data file.
4. Finish with a README that explains how to run the app and names the class and method showing each mandatory requirement.
