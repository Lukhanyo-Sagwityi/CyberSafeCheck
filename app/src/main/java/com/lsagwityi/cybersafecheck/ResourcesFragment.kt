package com.lsagwityi.cybersafecheck

import android.os.Bundle
import android.os.Trace.isEnabled
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebViewClient
import androidx.fragment.app.Fragment
import androidx.activity.OnBackPressedCallback
import com.lsagwityi.cybersafecheck.databinding.FragmentResourcesBinding

class ResourcesFragment : Fragment() {

    private var binding:FragmentResourcesBinding? = null
    private val bind get() = checkNotNull(binding)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding =FragmentResourcesBinding.inflate(inflater, container, false)
        return bind.root
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        bind.resourcesWebView.apply {
            webViewClient = WebViewClient()
            settings.javaScriptEnabled = false
            loadUrl("https://haveibeenpwned.com/FAQs")
        }
        requireActivity().onBackPressedDispatcher.addCallback(
         viewLifecycleOwner, object : OnBackPressedCallback(true) {

          override fun handleOnBackPressed() {
            if (bind.resourcesWebView.canGoBack()) {
              bind.resourcesWebView.goBack()
               } else {
                isEnabled = false
                requireActivity().onBackPressedDispatcher.onBackPressed()
               }
          }
         }
        )
    }

    override fun onDestroyView() {
        binding?.resourcesWebView?.destroy()
        binding = null

        super.onDestroyView()
    }
}