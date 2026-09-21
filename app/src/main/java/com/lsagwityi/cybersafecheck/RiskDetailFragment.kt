package com.lsagwityi.cybersafecheck

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.lsagwityi.cybersafecheck.database.CyberSafeDabase
import com.lsagwityi.cybersafecheck.database.RiskRepository
import com.lsagwityi.cybersafecheck.databinding.FragmentRiskDetailBinding
import kotlinx.coroutines.launch

class RiskDetailFragment: Fragment() {
    private var binding : FragmentRiskDetailBinding? = null
    private val bind get()= checkNotNull(binding)
    private lateinit var repository: RiskRepository
    private var itemId: String?=null

    override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
       itemId=arguments?.getString(ARG_ITEM_ID)

        val database= CyberSafeDabase.getInstance(requireContext())
        repository= RiskRepository(riskDao = database.riskDao(),
            assessmentDao = database.assessmentDao())
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
       binding= FragmentRiskDetailBinding.inflate(inflater, container, false)
        return bind.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
      loadRiskDetails()
    }
    private fun loadRiskDetails(){
        val currentItemId =itemId?:return
        viewLifecycleOwner.lifecycleScope.launch {
            val riskAnswers= repository.getAll()
            val riskAnswer = riskAnswers.firstOrNull{
                it.itemId==currentItemId
            }
            if (riskAnswer!=null){
                bind.detailQuestionLabel.text=riskAnswer.question
                bind.detailCategoryLabel.text=riskAnswer.category
                bind.detailExplanationLabel.text=getExplanation(riskAnswer.question)
            }
        }
    }
    private fun getExplanation(question: String): String{
        val riskItem= RiskLab.riskItems.firstOrNull{
         it.questions==question
        }
        return riskItem?.explanations?:""
    }
    override fun onDestroyView() {
        super.onDestroyView()
        binding= null
    }
    companion object{
        private const val ARG_ITEM_ID= "item_id"

        fun newInstance(itemId: String): RiskDetailFragment{
            return RiskDetailFragment().apply {
                arguments= Bundle().apply{
                    putString(ARG_ITEM_ID, itemId)
                }
            }
        }
    }
}