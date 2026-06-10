package com.corneflex.headertab

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

/**
 * ViewPager2 adapter that holds one fragment per tab.
 *
 * @param pages List of (label, fragment) pairs – one entry per tab.
 */
class TabPagerAdapter(
    activity: FragmentActivity,
    private val pages: List<Pair<String, Fragment>>
) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = pages.size

    override fun createFragment(position: Int): Fragment = pages[position].second
}
