package com.quicksoft.customenativeads

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.annotation.MainThread
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions

class MainActivity : AppCompatActivity() {
    companion object {
        var nativeAd: NativeAd? = null
        var adapter: RecentSearchAdapter? = null
    }

    private lateinit var recyclerviewrecent: RecyclerView
    private val userList = listOf(
        UserData("https://iquickdummydata.s3.eu-north-1.amazonaws.com/dummy/image1.png","avajohnson22","Ava Johnson"),
        UserData("https://iquickdummydata.s3.eu-north-1.amazonaws.com/dummy/image2.png","williamharris19","William Harris"),
        UserData("https://iquickdummydata.s3.eu-north-1.amazonaws.com/dummy/image3.png","noahwhite86","Noah White"),
        UserData("https://iquickdummydata.s3.eu-north-1.amazonaws.com/dummy/image4.png","isabellathomas91","Isabella Thomas"),
        UserData("https://iquickdummydata.s3.eu-north-1.amazonaws.com/dummy/image5.png","avawhite44","Ava White"),
        UserData("https://iquickdummydata.s3.eu-north-1.amazonaws.com/dummy/image6.png","liamharris90","Liam Harris"),
        UserData("https://iquickdummydata.s3.eu-north-1.amazonaws.com/dummy/image7.png","isabellajohnson39","Isabella Johnson"),
        UserData("https://iquickdummydata.s3.eu-north-1.amazonaws.com/dummy/image8.png","noahjohnson41","Noah Johnson"),
        UserData("https://iquickdummydata.s3.eu-north-1.amazonaws.com/dummy/image9.png","isabellawhite26","Isabella White"),
        UserData("https://iquickdummydata.s3.eu-north-1.amazonaws.com/dummy/image10.png","avamartin33","Ava Martin"),
        UserData("https://iquickdummydata.s3.eu-north-1.amazonaws.com/dummy/image11.png","williamanderson17","William Anderson"),
        UserData("https://iquickdummydata.s3.eu-north-1.amazonaws.com/dummy/image12.png","jamesharris22","James Harris"),
        UserData("https://iquickdummydata.s3.eu-north-1.amazonaws.com/dummy/image13.png","emmajohnson40","Emma Johnson"),
        UserData("https://iquickdummydata.s3.eu-north-1.amazonaws.com/dummy/image14.png","oliviajackson23","Olivia Jackson"),
        )


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        recyclerviewrecent = findViewById(R.id.recyclerviewrecent)

        recyclerviewrecent.layoutManager = LinearLayoutManager(this@MainActivity)
        adapter = RecentSearchAdapter(userList.toMutableList(), this@MainActivity){

        }

        recyclerviewrecent.layoutManager = LinearLayoutManager(this@MainActivity)
        recyclerviewrecent.adapter =
          adapter

        LoadOnceAd()

    }

    fun LoadOnceAd() {
        val builder = AdLoader.Builder(this@MainActivity, "ca-app-pub-3940256099942544/2247696110")

        builder.forNativeAd { unifiedNativeAd ->
            nativeAd?.destroy()
            nativeAd = unifiedNativeAd
        }

        val adOptions = NativeAdOptions.Builder().build()
        builder.withNativeAdOptions(adOptions)

        val adLoader = builder.withAdListener(object : AdListener() {
            override fun onAdFailedToLoad(p0: LoadAdError) {

            }

            override fun onAdLoaded() {
                super.onAdLoaded()
                adapter?.notifyDataSetChanged()

            }
        }).build()

        adLoader.loadAd(AdRequest.Builder().build())
    }
}