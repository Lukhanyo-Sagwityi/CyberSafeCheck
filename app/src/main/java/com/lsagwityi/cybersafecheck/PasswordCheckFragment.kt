package com.lsagwityi.cybersafecheck

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.lsagwityi.cybersafecheck.databinding.FragmentPasswordCheckBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PasswordCheckFragment : Fragment() {
    private var binding: FragmentPasswordCheckBinding? = null
    private val bind get() = checkNotNull(binding)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
          savedInstanceState: Bundle?): View {
       binding = FragmentPasswordCheckBinding.inflate(inflater, container, false)
        return bind.root
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        bind.checkExposureButton.setOnClickListener {
            checkPasswordExposure()
        }
    }
    private fun checkPasswordExposure() {
        val password = bind.passwordInput.text.toString()
        if (password.isBlank()) {
            bind.passwordInput.error = "Please enter a password"
            return
        }
        bind.passwordResult.text = "Checking..."
        bind.checkExposureButton.isEnabled = false

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val breachCount = withContext(Dispatchers.IO) {
                        checkPasswordAgainstHibp(password)
                }

                bind.passwordResult.text =
                    if (breachCount > 0) {
                        "Found $breachCount times, consider changing this password"
                    } else {

                        "Not found in known breaches"
                    }
            } catch (exception: Exception) {
                bind.passwordResult.text = "Unable to check password right now"
            } finally {
                bind.checkExposureButton.isEnabled = true
            }
        }
    }
    private suspend fun checkPasswordAgainstHibp(password: String): Int {
        val fullHash =Sha1Util.hash(password)
        val prefix = fullHash.take(5)
        val suffix = fullHash.drop(5)
        val responseBody =PwnedPasswordsClient.api.checkRange(prefix)
        val responseText: String = responseBody.string()
        val matchingLine: String? =responseText.lineSequence().firstOrNull { line: String ->
        val returnedSuffix: String =line.substringBefore(":").trim()
            returnedSuffix.equals(suffix, ignoreCase = true)
        }
        if (matchingLine == null) {
            return 0
        }
        return matchingLine.substringAfter(":").trim().toIntOrNull() ?: 0
    }
    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}