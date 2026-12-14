package com.example.firebasecrud

import android.app.Application
import com.google.firebase.database.FirebaseDatabase

class FirebaseCrudApp : Application() {

    override fun onCreate() {
        super.onCreate()

        runCatching {
            FirebaseDatabase.getInstance().setPersistenceEnabled(true)
        }
    }
}
