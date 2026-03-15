package com.example.keepnote

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.keepnote.for_note.NoteFragment
import com.example.keepnote.for_todo.TodoFragment

class ViewPagerAdapter(fragmentActivity: FragmentActivity) : FragmentStateAdapter(fragmentActivity) {

    // The number of pages (Tabs) you have
    override fun getItemCount(): Int = 2

    // This function creates the fragment instance for the specific position
    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> NoteFragment()    // Position 0: The Notes screen
            1 -> TodoFragment()    // Position 1: The To-Dos screen
            else -> NoteFragment()
        }
    }
}