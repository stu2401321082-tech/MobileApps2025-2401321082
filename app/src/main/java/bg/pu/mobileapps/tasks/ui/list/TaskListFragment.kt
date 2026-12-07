package bg.pu.mobileapps.tasks.ui.list

import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.view.MenuProvider
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.navigation.fragment.findNavController
import bg.pu.mobileapps.tasks.R
import bg.pu.mobileapps.tasks.databinding.FragmentTaskListBinding
import bg.pu.mobileapps.tasks.ui.edit.TaskEditFragment
import bg.pu.mobileapps.tasks.util.ShareHelper
import bg.pu.mobileapps.tasks.util.ShareTextBuilder
import com.google.android.material.snackbar.Snackbar

class TaskListFragment : Fragment() {

    private var _binding: FragmentTaskListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TaskListViewModel by viewModels { TaskListViewModel.Factory }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTaskListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = TaskAdapter(
            onClick = { task -> openEditor(task.id) },
            onToggleDone = { task -> viewModel.toggleDone(task) },
            onShare = { task -> ShareHelper.share(requireContext(), ShareTextBuilder.build(task)) }
        )
        binding.taskList.adapter = adapter

        viewModel.tasks.observe(viewLifecycleOwner) { tasks ->
            adapter.submitList(tasks)
            binding.emptyText.isVisible = tasks.isEmpty()
        }

        binding.fabAdd.setOnClickListener { openEditor(NEW_TASK_ID) }

        requireActivity().addMenuProvider(
            object : MenuProvider {
                override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                    menuInflater.inflate(R.menu.menu_task_list, menu)
                }

                override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                    if (menuItem.itemId != R.id.action_share_all) return false
                    val text = viewModel.shareAllText()
                    if (text == null) {
                        Snackbar.make(
                            binding.root,
                            R.string.nothing_to_share,
                            Snackbar.LENGTH_SHORT
                        ).show()
                    } else {
                        ShareHelper.share(requireContext(), text)
                    }
                    return true
                }
            },
            viewLifecycleOwner,
            Lifecycle.State.RESUMED
        )
    }

    private fun openEditor(taskId: Long) {
        findNavController().navigate(
            R.id.taskEditFragment,
            bundleOf(TaskEditFragment.ARG_TASK_ID to taskId)
        )
    }

    override fun onDestroyView() {

        binding.taskList.adapter = null
        _binding = null
        super.onDestroyView()
    }

    private companion object {
        const val NEW_TASK_ID = -1L
    }
}