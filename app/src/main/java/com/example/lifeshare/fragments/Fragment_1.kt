package com.example.lifeshare.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.lifeshare.PreLogin
import com.example.lifeshare.R

class Fragment_1 : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val rootView: View = inflater.inflate(R.layout.fragment_1, container, false)
        val getStartedTextView = rootView.findViewById<TextView>(R.id.Get_Started)

        getStartedTextView.setOnClickListener { // Start the login activity here
            val loginIntent = Intent(activity, PreLogin::class.java)
            startActivity(loginIntent)

        }
        return rootView


    }

}
