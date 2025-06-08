# Group-3-CSCI3130-S25


## Getting Started
Clone the project locally and switch to master branch (this is our root development branch) all
features being developed should branch off of master and make sure your PR points to master and not main.

Other requirements
- API 35
- Java 17
- gradle 8.11.1

## Recommendations
Put all classes into their proper subdirectories to keep our repo clean, i.e., activity files should be
in activity, models should be in models, etc. Add new folders as necessary.

Always do code review, never merge without having your code reviewed first, any pull request to master 
and main should be reviewed by two other people outside of your pair. After code review let the pair that made the
PR but DO NOT MERGE IT YOURSELF!! Let the people who made the PR merge it as they might want to implement
something else to the PR before merging or catch a bug that code reviewers missed.

Only the people who made the PR should merge to master after code review is done!

## Navigating the backend
This project follows the MVC protocol, activities need to use a controller to interact with other backend 
components such as the database API, atomic functions and reusable libs, and FirebaseAuth which is what
we are using for account authentication.

see https://firebase.google.com/docs/auth/android/firebaseui for firebaseAuth docs
see https://firebase.google.com/docs/database/android/start for firebase RtDB

### Views
Views should handle all front-end and non business critical stuff directly i.e., text validation etc before sending to
a controller for backend interactions.

### Controllers
Controllers should always be the main point of contact between views and models, all requests and
backend logic should be handled by a controller specific for the activity file, this is done to 
separate concerns between files.

i.e., AccountCreation -> AccountCreationController -> FirebaseAuth & RtDB

### Models
All models should extend BaseModel.java abstract class, this is to keep our models consistent so we
don't have different names for functions that do that same thing.

Add stuff into the BaseModel as seen fit especially if it is going to be reused by future models.

The read and write to the database has extensive comments and should be read before being used. see DatabaseRaw.java.

Reads will require the use of the DataCallback interface to send the gathered snapshot to wherever its needed.

### Utils
Should contain reusable functions and Firebase related things, stuff here should be classes or functions
that different controllers will reuse a lot 

## Testing
We are using TDD as our guiding protocol, write tests and commit them to a remote branch before starting
implementing the business logics, use mocks when needing to interact with the database so the tests don't actually
ping the database as we have a certain limit with Firebase free plan, plus it will pollute firebase which would
have to be cleaned up.

androidTest folder (Anything that the JVM cannot do on its own, i.e., requiring an emulated device)
- Espresso
- UIautomator

test (Business logic, Validation Logic, etc)
- Unit Tests

## Implementing Dependencies
Before including a new dependency discuss with group first

dependencies need to be added to the libs.versions.toml and added to the apps build.gradle.