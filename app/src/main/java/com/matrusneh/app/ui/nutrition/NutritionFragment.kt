package com.matrusneh.app.ui.nutrition

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.matrusneh.app.R
import com.matrusneh.app.databinding.FragmentNutritionBinding
import com.matrusneh.app.viewmodel.NutritionViewModel

data class FoodItem(
    val id: String,
    val name: String,
    val description: String
)

class NutritionFragment : Fragment() {

    private var _binding: FragmentNutritionBinding? = null
    private val binding get() = _binding!!

    private val viewModel: NutritionViewModel by activityViewModels()

    private val foodItems = listOf(
        FoodItem("ragi",       "Ragi (Finger Millet)",  "Rich in calcium • 1 cup ragi mudde or roti"),
        FoodItem("rice",       "Rice / Jowar",           "Energy source • 2 cups cooked"),
        FoodItem("dal",        "Dal / Lentils",          "Protein & iron • 1 cup cooked dal"),
        FoodItem("horsegram",  "Horsegram (Hurali)",     "Local superfood • 1/2 cup"),
        FoodItem("spinach",    "Spinach / Palak",        "Iron & folate • 1 cup cooked"),
        FoodItem("drumstick",  "Drumstick (Murungai)",   "Calcium & vitamins • 5–6 pieces"),
        FoodItem("vegetables", "Seasonal Vegetables",    "Mixed greens & gourds • 1 cup")
    )

    private val checkedState = mutableMapOf<String, Boolean>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNutritionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        foodItems.forEach { checkedState[it.id] = false }
        setupFoodItems()
        observeViewModel()
    }

    private fun setupFoodItems() {
        val itemViews = mapOf(
            "ragi"       to binding.itemRagi.root,
            "rice"       to binding.itemRice.root,
            "dal"        to binding.itemDal.root,
            "horsegram"  to binding.itemHorsegram.root,
            "spinach"    to binding.itemSpinach.root,
            "drumstick"  to binding.itemDrumstick.root,
            "vegetables" to binding.itemVegetables.root
        )

        foodItems.forEach { food ->
            val itemView = itemViews[food.id] ?: return@forEach
            itemView.findViewById<TextView>(R.id.tv_food_name).text = food.name
            itemView.findViewById<TextView>(R.id.tv_food_desc).text = food.description

            itemView.setOnClickListener {
                val current = checkedState[food.id] ?: false
                viewModel.toggleItem(food.id, current)
                checkedState[food.id] = !current
                val ivCheckbox = itemView.findViewById<ImageView>(R.id.iv_checkbox)
                updateCheckboxVisual(ivCheckbox, !current)
                updateProgress()
            }
        }
    }

    private fun observeViewModel() {
        viewModel.todayItems.observe(viewLifecycleOwner) { items ->
            val checkedIds = items.filter { it.isChecked }.map { it.itemId }.toSet()

            val itemViews = mapOf(
                "ragi"       to binding.itemRagi.root,
                "rice"       to binding.itemRice.root,
                "dal"        to binding.itemDal.root,
                "horsegram"  to binding.itemHorsegram.root,
                "spinach"    to binding.itemSpinach.root,
                "drumstick"  to binding.itemDrumstick.root,
                "vegetables" to binding.itemVegetables.root
            )

            foodItems.forEach { food ->
                val isChecked = food.id in checkedIds
                checkedState[food.id] = isChecked
                val itemView = itemViews[food.id] ?: return@forEach
                val ivCheckbox = itemView.findViewById<ImageView>(R.id.iv_checkbox)
                updateCheckboxVisual(ivCheckbox, isChecked)
            }
            updateProgress()
        }

        viewModel.checkedCount.observe(viewLifecycleOwner) { count ->
            binding.progressNutrition.progress = count
            binding.tvProgressPill.text = "$count of 7"

            if (count >= 7) {
                binding.tvProgressPill.setBackgroundResource(R.drawable.bg_pill_green)
                binding.tvProgressPill.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.accent_green)
                )
            } else {
                binding.tvProgressPill.setBackgroundResource(R.drawable.bg_pill_orange)
                binding.tvProgressPill.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.accent_orange)
                )
            }
        }
    }

    private fun updateCheckboxVisual(iv: ImageView, isChecked: Boolean) {
        if (isChecked) {
            iv.setImageResource(R.drawable.ic_checkbox_checked)
            iv.setColorFilter(ContextCompat.getColor(requireContext(), R.color.accent_green))
        } else {
            iv.setImageResource(R.drawable.ic_checkbox_unchecked)
            iv.clearColorFilter()
        }
    }

    private fun updateProgress() {
        val count = checkedState.values.count { it }
        binding.progressNutrition.progress = count
        binding.tvProgressPill.text = "$count of 7"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}