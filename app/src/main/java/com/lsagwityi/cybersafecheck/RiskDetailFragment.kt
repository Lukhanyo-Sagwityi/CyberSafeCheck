package com.lsagwityi.cybersafecheck

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.lsagwityi.cybersafecheck.databinding.FragmentRiskDetailBinding

class RiskDetailFragment: Fragment() {
    private var binding : FragmentRiskDetailBinding? = null
    private val bind get()= checkNotNull(binding)

    private var riskItemIndex: Int = -1


    override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
        riskItemIndex=requireArguments().getInt(ARG_RISK_INDEX)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
       binding= FragmentRiskDetailBinding.inflate(inflater, container, false)
        return bind.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val riskItem= RiskLab.riskItems[riskItemIndex]

        bind.riskQuestion.text=riskItem.questions
        bind.riskCategory.text=riskItem.category.name
        bind.riskExplanation.text=riskItem.explanations
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding= null
    }
    companion object{
        private const val ARG_RISK_INDEX= "Risk_Index"

        fun newInstance(index: Int): RiskDetailFragment{
            return RiskDetailFragment().apply {
                arguments = Bundle().apply{
                    putInt(ARG_RISK_INDEX, index)
                }
            }
        }
    }
}