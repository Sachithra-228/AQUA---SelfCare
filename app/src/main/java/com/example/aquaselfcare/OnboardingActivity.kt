package com.example.aquaselfcare

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.button.MaterialButton
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator

class OnboardingActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding)

        val viewPager = findViewById<ViewPager2>(R.id.view_pager)
        val tabLayout = findViewById<TabLayout>(R.id.tab_indicator)
        val skipButton = findViewById<MaterialButton>(R.id.btn_skip)
        val nextButton = findViewById<MaterialButton>(R.id.btn_next)
        val getStartedButton = findViewById<MaterialButton>(R.id.btn_get_started)

        val pages = listOf(
            OnboardingPage(R.drawable.onboard_1, getString(R.string.onb_title_1), getString(R.string.onb_sub_1)),
            OnboardingPage(R.drawable.onboard_2, getString(R.string.onb_title_2), getString(R.string.onb_sub_2)),
            OnboardingPage(R.drawable.onboard_3, getString(R.string.onb_title_3), getString(R.string.onb_sub_3)),
        )

        val adapter = OnboardingPagerAdapter(this, pages)
        viewPager.adapter = adapter

        TabLayoutMediator(tabLayout, viewPager) { _, _ -> }.attach()

        skipButton.setOnClickListener { finishOnboarding() }
        getStartedButton.setOnClickListener { finishOnboarding() }

        nextButton.setOnClickListener {
            val next = viewPager.currentItem + 1
            if (next < pages.size) viewPager.currentItem = next else finishOnboarding()
        }

        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                val isLast = position == pages.lastIndex
                nextButton.visibility = if (isLast) ViewPager2.GONE else ViewPager2.VISIBLE
                getStartedButton.visibility = if (isLast) ViewPager2.VISIBLE else ViewPager2.GONE
                skipButton.visibility = if (isLast) ViewPager2.GONE else ViewPager2.VISIBLE
            }
        })
    }

    private fun finishOnboarding() {
        getSharedPreferences("onboarding", MODE_PRIVATE)
            .edit()
            .putBoolean("completed", true)
            .apply()
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}

data class OnboardingPage(
    val imageRes: Int,
    val title: String,
    val subtitle: String
)

