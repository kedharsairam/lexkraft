package com.kedharsairam.lexkraft

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.kedharsairam.lexkraft.ui.AppRoot

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val vm: LexViewModel = ViewModelProvider(this)[LexViewModel::class.java]
        setContent { AppRoot(vm) }
    }
}
