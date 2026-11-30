package com.example.appsdokter

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2


class BerandaFragment : Fragment(R.layout.activity_beranda) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val cardBuatJanji = view.findViewById<LinearLayout>(
            R.id.cardBuatJanji
        )

        cardBuatJanji.setOnClickListener {
            val intent = Intent(
                requireContext(),
                ActivityPilihFasilitas::class.java
            )
            startActivity(intent)
        }

        val viewPager = view.findViewById<ViewPager2>(R.id.viewPagerBanner)
        val bannerList = listOf(
            R.drawable.ai_health_banner,
            R.drawable.ai_health_banner1,
            R.drawable.ai_health_banner2
        )
        viewPager.adapter = BannerAdapter(bannerList)

        val cardGawatDarurat = view.findViewById<LinearLayout>(R.id.cardGawatDarurat)
        cardGawatDarurat.setOnClickListener {
            val intent = Intent(requireContext(), EmergencyActivity::class.java)
            startActivity(intent)
        }

        val cardCekAntrean = view.findViewById<LinearLayout>(R.id.cardCekAntrean)
        cardCekAntrean.setOnClickListener {
            val intent = Intent(requireContext(), QueueActiveActivity::class.java)
            startActivity(intent)
        }
    }
}