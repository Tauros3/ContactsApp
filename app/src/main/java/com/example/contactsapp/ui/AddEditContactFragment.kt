package com.example.contactsapp.ui.edit

import android.app.AlertDialog
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.contactsapp.R
import com.example.contactsapp.data.ContactDatabase
import com.example.contactsapp.data.ContactEntity
import com.example.contactsapp.data.ContactRepository
import com.example.contactsapp.viewmodel.ContactViewModel
import com.example.contactsapp.viewmodel.ContactViewModelFactory
import kotlinx.coroutines.launch

class AddEditContactFragment : Fragment() {

    companion object {
        private const val ARG_ID = "contact_id"
        fun newInstance(id: Long? = null): AddEditContactFragment {
            return AddEditContactFragment().apply {
                arguments = Bundle().apply {
                    id?.let { putLong(ARG_ID, it) }
                }
            }
        }
    }

    private var editingId: Long? = null
    private lateinit var viewModel: ContactViewModel
    private lateinit var etFirstName: EditText
    private lateinit var etLastName: EditText
    private lateinit var etPhone: EditText
    private lateinit var etEmail: EditText
    private lateinit var btnSave: Button
    private lateinit var btnDelete: Button

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_add_edit_contact, container, false)
        etFirstName = view.findViewById(R.id.etFirstName)
        etLastName = view.findViewById(R.id.etLastName)
        etPhone = view.findViewById(R.id.etPhone)
        etEmail = view.findViewById(R.id.etEmail)
        btnSave = view.findViewById(R.id.btnSave)
        btnDelete = view.findViewById(R.id.btnDelete)
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        val dao = ContactDatabase.getInstance(requireContext()).contactDao()
        val repo = ContactRepository(dao)
        viewModel = ViewModelProvider(
            requireActivity(),
            ContactViewModelFactory(repo)
        ).get(ContactViewModel::class.java)

        editingId = arguments?.takeIf { it.containsKey(ARG_ID) }?.getLong(ARG_ID)

        if (editingId != null) {
            lifecycleScope.launch {
                val c = viewModel.getContactById(editingId!!)
                c?.let {
                    etFirstName.setText(it.firstName)
                    etLastName.setText(it.lastName)
                    etPhone.setText(it.phone)
                    etEmail.setText(it.email)
                }
            }
        }

        // Save action
        btnSave.setOnClickListener {
            val first = etFirstName.text.toString().trim()
            val last = etLastName.text.toString().trim()
            val phone = etPhone.text.toString().trim()
            val email = etEmail.text.toString().trim().ifEmpty { null }

            if (first.isEmpty() || last.isEmpty() || phone.isEmpty()) {
                Toast.makeText(requireContext(), "Συμπλήρωσε όλα τα απαραίτητα πεδία", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val contact = if (editingId != null) {
                ContactEntity(
                    id = editingId!!,
                    firstName = first,
                    lastName = last,
                    phone = phone,
                    email = email
                )
            } else {
                ContactEntity(
                    firstName = first,
                    lastName = last,
                    phone = phone,
                    email = email
                )
            }

            if (editingId != null) {
                viewModel.updateContact(contact) {
                    Toast.makeText(requireContext(), "Ενημερώθηκε", Toast.LENGTH_SHORT).show()
                    parentFragmentManager.popBackStack()
                }
            } else {
                viewModel.addContact(contact) {
                    Toast.makeText(requireContext(), "Προστέθηκε", Toast.LENGTH_SHORT).show()
                    parentFragmentManager.popBackStack()
                }
            }
        }

        btnDelete.visibility = if (editingId != null) View.VISIBLE else View.GONE

        btnDelete.setOnClickListener {
            if (editingId != null) {
                AlertDialog.Builder(requireContext())
                    .setTitle("Διαγραφή")
                    .setMessage("Είσαι σίγουρος/-η ότι θέλεις να διαγράψεις την επαφή;")
                    .setPositiveButton("Ναι") { _, _ ->
                        val contact = ContactEntity(id = editingId!!, firstName = "", lastName = "", phone = "")
                        viewModel.deleteContact(contact) {
                            Toast.makeText(requireContext(), "Διαγράφηκε", Toast.LENGTH_SHORT).show()
                            parentFragmentManager.popBackStack()
                        }
                    }
                    .setNegativeButton("Όχι", null)
                    .show()
            }
        }

    }
}
