package com.example.keepnote

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.example.keepnote.databinding.ActivityMainBinding
import androidx.core.graphics.toColorInt



class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
//
//    private lateinit var nativeAdManager: NativeAdManager
//    private val interstitialAdManager = InterstitialAdManager()
//    private val rewardedAdManager = RewardedAdManager()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val adapter = ViewPagerAdapter(this)
        binding.viewPager.adapter = adapter

        // 1. Handle Button Clicks
        binding.btnNotes.setOnClickListener {
            binding.viewPager.currentItem = 0
        }

        binding.btnTodos.setOnClickListener {
            binding.viewPager.currentItem = 1
        }

        // 2. Handle Swiping (Sync UI colors)
        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                updateNavUI(position)
            }
        })

        setupAds()
    }

    private fun updateNavUI(position: Int) {
        val activeColor = "#e6e4e1".toColorInt()
        val inactiveColor = Color.WHITE // or any default color

        if (position == 0) {
            binding.btnNotes.backgroundTintList = ColorStateList.valueOf(activeColor)
            binding.btnTodos.backgroundTintList = ColorStateList.valueOf(inactiveColor)
        } else {
            binding.btnNotes.backgroundTintList = ColorStateList.valueOf(inactiveColor)
            binding.btnTodos.backgroundTintList = ColorStateList.valueOf(activeColor)
        }
    }

    private fun setupAds() {
//        nativeAdManager = NativeAdManager(this)
//
//        interstitialAdManager.loadAd(this)
//        rewardedAdManager.loadAd(this)
    }
}