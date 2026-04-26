package com.example.lifeshare.Adapters

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.lifeshare.fragments.Fragment_0
import com.example.lifeshare.fragments.Fragment_01
import com.example.lifeshare.fragments.Fragment_1

class MyPagerAdapter(fa: FragmentActivity?) : FragmentStateAdapter(fa!!) {
    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 ->  Fragment_0()
            1 -> Fragment_01()
            2 -> Fragment_1()
            else -> throw IllegalArgumentException("Invalid position")
        }
    }

    override fun getItemCount(): Int {
        return 3
    }
}
