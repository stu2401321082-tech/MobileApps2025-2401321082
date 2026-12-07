package bg.pu.mobileapps.tasks.ui.edit

import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.navigation.fragment.findNavController
import bg.pu.mobileapps.tasks.R
import bg.pu.mobileapps.tasks.data.Priority
import bg.pu.mobileapps.tasks.data.Task
import bg.pu.mobileapps.tasks.databinding.FragmentTaskEditBinding
import bg.pu.mobileapps.tasks.util.ShareHelper
import bg.pu.mobileapps.tasks.util.ShareTextBuilder
import bg.pu.mobileapps.tasks.util.SharedTextParser
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class TaskEditFragment : Fragment() {

    private var _binding: FragmentTaskEditBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TaskEditViewModel by viewModels { TaskEditViewModel.Factory }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTaskEditBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val taskId = arguments?.getLong(ARG_TASK_ID, -1L) ?: -1L
        val sharedText = arguments?.getString(ARG_SHARED_TEXT)

        viewModel.load(taskId)

        // Нова задача от текст, споделен от друго приложение
        if (taskId <= 0 && sharedText != null && !viewModel.formInitialized) {
            viewModel.formInitialized = true
            val parsed = SharedTextParser.parse(sharedText)
            binding.titleInput.setText(parsed.title)
            binding.descriptionInput.setText(parsed.description)
        }

        viewModel.task.observe(viewLifecycleOwner) { task ->
            if (task != null && !viewModel.formInitialized) {
                viewModel.formInitialized = true
                fillForm(task)
            }
            requireActivity().invalidateMenu()
        }

        viewModel.titleError.observe(viewLifecycleOwner) { hasError ->
            binding.titleLayout.error =
                if (hasError) getString(R.string.error_empty_title) else null
        }

        viewModel.finished.observe(viewLifecycleOwner) { finished ->
            if (finished) findNavController().navigateUp()
        }

        binding.saveButton.setOnClickListener {
            viewModel.save(
                title = binding.titleInput.text?.toString().orEmpty(),
                description = binding.descriptionInput.text?.toString().orEmpty(),
                priority = selectedPriority()
            )
        }

        requireActivity().addMenuProvider(
            object : MenuProvider {
                override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                    menuInflater.inflate(R.menu.menu_task_edit, menu)
                }

                override fun onPrepareMenu(menu: Menu) {
                    // Сподели и Изтрий се виждат само при съществуваща задача.
                    val isExisting = viewModel.task.value != null
                    menu.findItem(R.id.action_share)?.isVisible = isExisting
                    menu.findItem(R.id.action_delete)?.isVisible = isExisting
                }

                override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                    val task = viewModel.task.value ?: return false
                    return when (menuItem.itemId) {
                        R.id.action_share -> {
                            ShareHelper.share(requireContext(), ShareTextBuilder.build(task))
                            true
                        }
                        R.id.action_delete -> {
                            confirmDelete()
                            true
                        }
                        else -> false
                    }
                }
            },
            viewLifecycleOwner,
            Lifecycle.State.RESUMED
        )
    }

    private fun fillForm(task: Task) {
        binding.titleInput.setText(task.title)
        binding.descriptionInput.setText(task.description)
        binding.priorityGroup.check(
            when (task.priority) {
                Priority.LOW -> R.id.chip_low
                Priority.MEDIUM -> R.id.chip_medium
                Priority.HIGH -> R.id.chip_high
            }
        )
    }

    private fun selectedPriority(): Priority = when (binding.priorityGroup.checkedChipId) {
        R.id.chip_low -> Priority.LOW
        R.id.chip_high -> Priority.HIGH
        else -> Priority.MEDIUM
    }

    private fun confirmDelete() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.delete_confirm_title)
            .setMessage(R.string.delete_confirm_message)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete) { _, _ -> viewModel.delete() }
            .show()
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    companion object {
        const val ARG_TASK_ID = "taskId"
        const val ARG_SHARED_TEXT = "sharedText"
    }
}