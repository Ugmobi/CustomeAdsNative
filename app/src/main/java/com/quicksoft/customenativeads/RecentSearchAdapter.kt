package com.quicksoft.customenativeads

import android.app.Activity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.TranslateAnimation
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.appcompat.widget.AppCompatTextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import com.mikhaellopez.circularimageview.CircularImageView
import com.quicksoft.customenativeads.MainActivity.Companion.nativeAd

class RecentSearchAdapter(
    val followersList: MutableList<UserData>,
    private val activity: Activity,
    private val onListUpdated: (List<UserData>) -> Unit
) : RecyclerView.Adapter<RecentSearchAdapter.BaseViewHolder>() {

    companion object {
        private const val VIEW_TYPE_USER = 0
        private const val VIEW_TYPE_AD = 1
    }

    /** Safely calculate total items including ads */
    override fun getItemCount(): Int {
        if (followersList.isEmpty()) return 0
        val adCount = (followersList.size - 1) / 2 // every 2 users
        return followersList.size + adCount
    }

    /** Determine view type: every 3rd position is an ad, except first item */
    override fun getItemViewType(position: Int): Int {
        return if (position != 0 && (position + 1) % 3 == 0) VIEW_TYPE_AD else VIEW_TYPE_USER
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        return if (viewType == VIEW_TYPE_AD) {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.ad_item, parent, false)
            AdViewHolder(view)
        } else {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_followers, parent, false)
            UserViewHolder(view)
        }
    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
        if (getItemViewType(position) == VIEW_TYPE_AD) {
            val adHolder = holder as AdViewHolder
            val ad = nativeAd // immutable local copy
            if (ad != null) {
                val frameLayout = adHolder.adContainer

                // Only add adView if not already added
                if (frameLayout.childCount == 0) {
                    val adView = LayoutInflater.from(activity)
                        .inflate(
                            R.layout.native_searchuserlayout,
                            frameLayout,
                            false
                        ) as NativeAdView
                    populateUnifiedNativeAdView(ad, adView)
                    frameLayout.addView(adView)
                }
            } else {
                // optional: show placeholder or hide container
                adHolder.adContainer.removeAllViews()
            }
        } else {
            val userHolder = holder as UserViewHolder
            val userIndex = getUserIndex(position)
            val user = followersList[userIndex]
            bindUser(userHolder, user)
        }
    }


    /** Map adapter position to user list index */
    private fun getUserIndex(position: Int): Int {
        val adsBefore = (position + 1) / 3
        return position - adsBefore
    }

    /** Bind user data */
    private fun bindUser(holder: UserViewHolder, user: UserData) {
        holder.viewProfile.visibility = View.VISIBLE

        if (user.fullname.isNullOrBlank()) {
            holder.usernameText.visibility = View.GONE
            holder.nameText.text = "@${user.username}"
        } else {
            holder.nameText.text = user.fullname
            holder.usernameText.text = "@${user.username}"
        }

        Glide.with(activity).load(user.profilepicurl).into(holder.profilePhoto)

    }



    /** Populate native ad view safely with shine animation */
    private fun populateUnifiedNativeAdView(
        nativeAd: NativeAd,
        adView: NativeAdView
    ) {
        // Setup ad assets
        adView.headlineView = adView.findViewById(R.id.ad_title)
        adView.callToActionView = adView.findViewById(R.id.ad_call_to_action)
        adView.iconView = adView.findViewById(R.id.applogo)
        adView.bodyView = adView.findViewById(R.id.ad_provider)
       // adView.mediaView = adView.findViewById(R.id.ad_media)

        // Bind headline
        adView.headlineView?.let { view ->
            if (nativeAd.headline.isNullOrEmpty()) view.visibility = View.INVISIBLE
            else {
                view.visibility = View.VISIBLE
                (view as? AppCompatTextView)?.text = nativeAd.headline
            }
        }

        // Bind call to action
        adView.callToActionView?.let { view ->
            if (nativeAd.callToAction.isNullOrEmpty()) view.visibility = View.INVISIBLE
            else {
                view.visibility = View.VISIBLE
                (view as? AppCompatTextView)?.text = nativeAd.callToAction
            }
        }

        // Bind icon
        adView.iconView?.let { view ->
            val icon = nativeAd.icon
            if (icon == null) view.visibility = View.GONE
            else {
                (view as? CircularImageView)?.setImageDrawable(icon.drawable)
                view.visibility = View.VISIBLE
            }
        }

        // Bind body
        adView.bodyView?.let { view ->
            if (nativeAd.body.isNullOrEmpty()) view.visibility = View.INVISIBLE
            else {
                view.visibility = View.VISIBLE
                (view as? AppCompatTextView)?.text = nativeAd.body
            }
        }

        // Bind media
//        adView.mediaView?.let { media ->
//            nativeAd.mediaContent?.let { mediaContent ->
//                media.setMediaContent(mediaContent)
//                media.visibility = View.VISIBLE
//            } ?: run { media.visibility = View.GONE }
//        }

        // Set the native ad
        adView.setNativeAd(nativeAd)

        // --- Start lifecycle-safe shine animation ---
        startShineAnimation(adView)
    }

    /** Lifecycle-aware shine animation for native ads */
    private fun startShineAnimation(adView: NativeAdView) {
        val shine: ImageView = adView.findViewById(R.id.shine)
        val selectUserLinearLyt: LinearLayout = adView.findViewById(R.id.selectUserLinearLyt)

        fun animate() {
            if (adView.isAttachedToWindow) { // Ensure view is alive
                val anim = TranslateAnimation(
                    0f,
                    (selectUserLinearLyt.width + shine.width).toFloat(),
                    0f,
                    0f
                ).apply {
                    duration = 700
                    fillAfter = false
                    interpolator = AccelerateDecelerateInterpolator()
                }
                shine.startAnimation(anim)
                // Repeat after 2 seconds
                shine.postDelayed({ animate() }, 2000)
            }
        }
        animate()
    }


    /** ViewHolders */
    open class BaseViewHolder(view: View) : RecyclerView.ViewHolder(view)

    class UserViewHolder(view: View) : BaseViewHolder(view) {
        val profilePhoto: CircularImageView = view.findViewById(R.id.profilePhoto)
        val nameText: TextView = view.findViewById(R.id.nameText)
        val usernameText: TextView = view.findViewById(R.id.usernameText)
        val viewProfile: RelativeLayout = view.findViewById(R.id.basic_information)
    }

    class AdViewHolder(view: View) : BaseViewHolder(view) {
        val adContainer: FrameLayout = view.findViewById(R.id.fl_adplaceholder)
    }
}
