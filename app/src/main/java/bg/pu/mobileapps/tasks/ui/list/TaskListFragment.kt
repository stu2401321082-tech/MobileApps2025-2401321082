package bg.pu.mobileapps.tasks.ui.list

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import bg.pu.mobileapps.tasks.R
import bg.pu.mobileapps.tasks.databinding.FragmentTaskListBinding
import bg.pu.mobileapps.tasks.ui.edit.TaskEditFragment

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
            onToggleDone = { task -> viewModel.toggleDone(task) }
        )
        binding.taskList.adapter = adapter

        viewModel.tasks.observe(viewLifecycleOwner) { tasks ->
            adapter.submitList(tasks)
            binding.emptyText.isVisible = tasks.isEmpty()
        }

        binding.fabAdd.setOnClickListener { openEditor(NEW_TASK_ID) }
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