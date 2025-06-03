# Group-3-CSCI3130-S25


## Getting Started
Clone the project locally and switch to master branch (this is our root development branch) all
features being developed should branch off of master and make sure your PR points to master and not main.

Make sure the phone API is 35 as the project uses that, should be the newest option.

## Recommendations
Put all activity classes inside the Activities folder in the com.example.quickcash folder makes
it easier to find where a file belongs to if everything is separated by folders.

## Navigating the backend
This project follows the MVC protocol, activities need to use a controller to interact with other backend 
components such as the database API, atomic functions and reusable libs, and FirebaseAuth which is what
we are using for account authentication.

see https://firebase.google.com/docs/auth/android/firebaseui for firebaseAuth docs
see https://firebase.google.com/docs/database/android/start for firebase RtDB

All models should extend BaseModel and anything that you think would be reused by other models should be placed
inside of the BaseModel.

The read and write to the database has extensive comments and should be read before being used. see DatabaseRaw.java.

Reads will require the use of the DataCallback interface to send the gathered snapshot to wherever its needed.