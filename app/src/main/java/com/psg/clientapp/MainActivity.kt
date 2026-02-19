package com.psg.clientapp

import android.content.ComponentName
import android.content.ContentValues.TAG
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.psg.clientapp.databinding.ActivityMainBinding
import com.psg.common.CryptoUtil
import com.psg.communication.IMessageService


class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private var service: IMessageService? = null


    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            try{
            service = IMessageService.Stub.asInterface(binder)
        }catch (e : Exception){
                Log.d(TAG, "onServiceConnected:  $e")
        }
        }
        override fun onServiceDisconnected(name: ComponentName?) {
            service = null
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val input = binding.etMessage
        val button = binding.btnSend
        val result = binding.tvResponse

        val intent = Intent().apply {
            setClassName(
                "com.psg.interfaceapp",
                "com.psg.interfaceapp.InterfaceService"
            )
        }

        bindService(intent, connection, BIND_AUTO_CREATE)

        button.setOnClickListener {
            if(input.text.toString().trim().isEmpty()){
                Toast.makeText(this@MainActivity, "Please Enter the  Text", Toast.LENGTH_SHORT).show()
            } else{
                val encrypted = CryptoUtil.encrypt(input.text.toString())
                val response = service?.sendMessage(encrypted)
                result.text = CryptoUtil.decrypt(response ?: "")
            }
        }

    }

    }


