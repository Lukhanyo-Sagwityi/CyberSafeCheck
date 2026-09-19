package com.lsagwityi.cybersafecheck

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.motion.widget.MotionScene
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.lsagwityi.cybersafecheck.databinding.FragmentChecklistBinding
import com.lsagwityi.cybersafecheck.databinding.ListItemRiskBinding

class ChecklistFragment: Fragment() {
 private var binding: FragmentChecklistBinding? = null
    private val bind get()= checkNotNull(binding)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentChecklistBinding.inflate(inflater, container,
            false)
        return bind.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        bind.riskRecycleView.layoutManager= LinearLayoutManager(requireContext())
        bind.riskRecycleView.adapter= RiskAdapter(RiskLab.riskItems){position ->
            parentFragmentManager.beginTransaction().replace(R.id.fragment,
                RiskDetailFragment.newInstance(position)).addToBackStack(null)
                .commit()
        }

    }

    override fun onDestroy() {
        super.onDestroy()
        binding=null
    }
    private class RiskHolder(
        private val binding: ListItemRiskBinding,
        private val onQuestionClick: (Int) -> Unit
    ): RecyclerView.ViewHolder(binding.root){
        fun bind(riskItem: RiskItem,
                 position: Int){
            binding.riskQuestion.text= riskItem.questions
            binding.riskSwitch.setOnCheckedChangeListener(null)
            binding.riskSwitch.isChecked=riskItem.isRisk

            binding.riskSwitch.setOnCheckedChangeListener { _, isChecked -> riskItem.isRisk=
                isChecked
                binding.riskSwitch.text=if(riskItem.isRisk) "Yes" else "No"
            }
            binding.riskQuestion.setOnClickListener {
                onQuestionClick(position)
            }
        }
    }
    private class RiskAdapter(private val riskItem: List<RiskItem>,
        private val onQuestionClick: (Int) -> Unit):
    RecyclerView.Adapter<RiskHolder>(){
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RiskHolder {
         val inflater= LayoutInflater.from(parent.context)
            val binding= ListItemRiskBinding.inflate(inflater, parent, false)
            return RiskHolder(binding, onQuestionClick)
        }

        override fun onBindViewHolder(holder: RiskHolder, position: Int) {
            val riskItem=riskItem[position]
            holder.bind(riskItem, position)
        }

        override fun getItemCount(): Int {
           return riskItem.size
        }
    }
}