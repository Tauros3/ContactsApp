package com.example.contactsapp.ui

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.SearchView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.contactsapp.R
import com.example.contactsapp.data.ContactDatabase
import com.example.contactsapp.data.ContactRepository
import com.example.contactsapp.ui.edit.AddEditContactFragment
import com.example.contactsapp.ui.list.ContactAdapter
import com.example.contactsapp.viewmodel.ContactViewModel
import com.example.contactsapp.viewmodel.ContactViewModelFactory
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ContactListFragment : Fragment() {

    private lateinit var viewModel: ContactViewModel
    private lateinit var adapter: ContactAdapter
    private lateinit var recyclerContacts: RecyclerView
    private lateinit var fabAdd: FloatingActionButton
    private lateinit var searchView: SearchView

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_contact_list, container, false)
        recyclerContacts = view.findViewById(R.id.recyclerContacts)
        fabAdd = view.findViewById(R.id.fabAdd)
        searchView = view.findViewById(R.id.searchView)
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val dao = ContactDatabase.getInstance(requireContext()).contactDao()
        val repo = ContactRepository(dao)
        viewModel = ViewModelProvider(requireActivity(), ContactViewModelFactory(repo)).get(ContactViewModel::class.java)

        adapter = ContactAdapter(onClick = { contact ->
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, AddEditContactFragment.newInstance(contact.id))
                .addToBackStack(null)
                .commit()
        }, onLongClick = { contact ->
            AlertDialog.Builder(requireContext())
                .setTitle("Διαγραφή")
                .setMessage("Είσαι σίγουρος/-η ότι θέλεις να διαγράψεις την επαφή;")
                .setPositiveButton("Ναι") { _, _ ->
                    viewModel.deleteContact(contact) {
                        Toast.makeText(requireContext(), "Διαγράφηκε", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Όχι", null)
                .show()
        })

        recyclerContacts.layoutManager = LinearLayoutManager(requireContext())
        recyclerContacts.adapter = adapter

        fabAdd.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, AddEditContactFragment.newInstance(null))
                .addToBackStack(null)
                .commit()
        }

        lifecycleScope.launch {
            viewModel.contacts.collectLatest { list ->
                adapter.submitList(list)
            }
        }

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                viewModel.setSearchQuery(query ?: "")
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                viewModel.setSearchQuery(newText ?: "")
                return true
            }
        })
    }
}
