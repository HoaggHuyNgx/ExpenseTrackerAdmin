package com.huy.expensetrackerappadmin.ui.expense

import android.Manifest
import android.app.DatePickerDialog
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.huy.expensetrackerappadmin.R
import com.huy.expensetrackerappadmin.databinding.ActivityAddEditExpenseBinding
import com.huy.expensetrackerappadmin.model.Expense
import com.huy.expensetrackerappadmin.util.ValidationUtils
import com.huy.expensetrackerappadmin.util.showToast
import com.huy.expensetrackerappadmin.util.textValue
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID
import kotlin.coroutines.resume

class AddEditExpenseActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_PROJECT_ID = com.huy.expensetrackerappadmin.util.Constants.EXTRA_PROJECT_ID
        const val EXTRA_EXPENSE_ID = com.huy.expensetrackerappadmin.util.Constants.EXTRA_EXPENSE_ID
        const val EXTRA_IS_EDIT_MODE = com.huy.expensetrackerappadmin.util.Constants.EXTRA_IS_EDIT_MODE
    }

    private lateinit var binding: ActivityAddEditExpenseBinding
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private val viewModel by lazy { com.huy.expensetrackerappadmin.viewmodel.ExpenseViewModel(this) }
    private var projectId: Long = 0L
    private var expenseId: Long = 0L
    private var expenseDate: String = ""
    private var latitude: Double? = null
    private var longitude: Double? = null
    private var locationLabel: String? = null
    private var addressLabel: String? = null

    private val locationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
            val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
            if (fineGranted || coarseGranted) {
                captureCurrentLocation()
            } else {
                showToast(getString(R.string.location_permission_denied))
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditExpenseBinding.inflate(layoutInflater)
        setContentView(binding.root)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        projectId = intent.getLongExtra(EXTRA_PROJECT_ID, 0L)
        expenseId = intent.getLongExtra(EXTRA_EXPENSE_ID, 0L)
        if (projectId <= 0L) {
            showToast(getString(R.string.expense_project_missing))
            finish()
            return
        }

        setupSpinners()
        binding.editExpenseDate.setOnClickListener { pickDate() }
        // Permission is requested only after the user taps the location button to follow contextual permission best practice.
        binding.buttonUseCurrentLocation.setOnClickListener { requestLocationPermission() }
        binding.buttonSaveExpense.setOnClickListener { confirmSave() }

        if (expenseId != 0L) {
            title = getString(R.string.expense_edit_title)
            binding.buttonSaveExpense.text = getString(R.string.expense_update)
            loadExpense()
        } else {
            title = getString(R.string.expense_add_title)
            generateExpenseCodeIfNeeded()
        }
    }

    private fun generateExpenseCodeIfNeeded() {
        // If the field is still empty in add mode, prefill it so the user does not need to type
        // a manual expense code every time a new record is created.
        if (binding.editExpenseCode.text?.isNotBlank() == true) return
        binding.editExpenseCode.setText(generateExpenseCode())
    }

    private fun generateExpenseCode(): String {
        // Use a short random suffix to keep codes readable while still making them unique enough
        // for quick manual entry and confirmation in the form.
        val raw = UUID.randomUUID().toString().uppercase(Locale.getDefault())
        return "EXP-${raw.take(8)}"
    }

    private fun setupSpinners() {
        binding.spinnerCurrency.adapter = ArrayAdapter.createFromResource(this, R.array.expense_currency_options, android.R.layout.simple_spinner_item).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        binding.spinnerExpenseType.adapter = ArrayAdapter.createFromResource(this, R.array.expense_type_options, android.R.layout.simple_spinner_item).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        binding.spinnerPaymentMethod.adapter = ArrayAdapter.createFromResource(this, R.array.expense_payment_method_options, android.R.layout.simple_spinner_item).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        binding.spinnerPaymentStatus.adapter = ArrayAdapter.createFromResource(this, R.array.expense_payment_status_options, android.R.layout.simple_spinner_item).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        binding.spinnerCurrency.setSelection(0)
        binding.spinnerExpenseType.setSelection(0)
        binding.spinnerPaymentMethod.setSelection(0)
        binding.spinnerPaymentStatus.setSelection(0)
    }

    private fun requestLocationPermission() {
        val fineGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (fineGranted || coarseGranted) {
            captureCurrentLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun captureCurrentLocation() {
        // Coroutines and the fused location task keep location work from blocking the UI.
        lifecycleScope.launch {
            try {
                val location = fusedLocationClient.lastLocation.awaitLocation()
                if (location == null) {
                    showToast(getString(R.string.location_unavailable))
                    return@launch
                }
                latitude = location.latitude
                longitude = location.longitude
                addressLabel = resolveLocationLabel(location.latitude, location.longitude)
                locationLabel = addressLabel
                updateLocationState()
                binding.editLocation.setText(locationLabel)
                showToast(getString(R.string.location_captured))
            } catch (_: SecurityException) {
                showToast(getString(R.string.location_permission_denied))
            } catch (_: Exception) {
                showToast(getString(R.string.location_capture_failed))
            }
        }
    }

    private fun updateLocationState() {
        val lat = latitude
        val lon = longitude
        binding.textLocationState.text = if (lat != null && lon != null) {
            addressLabel ?: locationLabel ?: getString(R.string.current_location_label)
        } else {
            getString(R.string.location_not_captured)
        }
        binding.textLatitude.text = ""
        binding.textLongitude.text = ""
    }

    private fun resolveLocationLabel(lat: Double, lon: Double): String {
        return try {
            val geocoder = Geocoder(this, Locale.getDefault())
            @Suppress("DEPRECATION")
            val addresses = geocoder.getFromLocation(lat, lon, 1)
            val address = addresses?.firstOrNull()
            when {
                address == null -> getString(R.string.current_location_label)
                !address.getAddressLine(0).isNullOrBlank() -> address.getAddressLine(0)
                !address.locality.isNullOrBlank() && !address.countryName.isNullOrBlank() ->
                    "${address.locality}, ${address.countryName}"
                !address.locality.isNullOrBlank() -> address.locality
                !address.countryName.isNullOrBlank() -> address.countryName
                else -> getString(R.string.current_location_label)
            }
        } catch (_: Exception) {
            getString(R.string.current_location_label)
        }
    }

    private suspend fun com.google.android.gms.tasks.Task<android.location.Location?>.awaitLocation(): android.location.Location? {
        return kotlinx.coroutines.suspendCancellableCoroutine { continuation ->
            addOnSuccessListener { continuation.resume(it) }
            addOnFailureListener { continuation.resume(null) }
            addOnCanceledListener { continuation.resume(null) }
        }
    }

    private fun pickDate() {
        val calendar = Calendar.getInstance()
        DatePickerDialog(this, { _, year, month, day ->
            val selected = Calendar.getInstance().apply { set(year, month, day) }
            expenseDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(selected.time)
            binding.editExpenseDate.setText(expenseDate)
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun confirmSave() {
        val expense = readExpenseFromForm()
        val error = ValidationUtils.validateExpense(this, expense)
        if (error != null) {
            showToast(error)
            return
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.confirm_save_expense)
            .setMessage(buildExpenseSummary(expense))
            .setPositiveButton(R.string.save) { _, _ -> saveExpense(expense) }
            .setNegativeButton(R.string.edit, null)
            .show()
    }

    private fun saveExpense(expense: Expense) {
        lifecycleScope.launch {
            val result = if (expenseId == 0L) {
                viewModel.addExpense(expense)
            } else {
                viewModel.updateExpense(expense.copy(id = expenseId))
            }
            when (result) {
                is com.huy.expensetrackerappadmin.viewmodel.ExpenseViewModel.ActionResult.Success -> {
                    showToast(result.message)
                    finish()
                }
                is com.huy.expensetrackerappadmin.viewmodel.ExpenseViewModel.ActionResult.Error -> showToast(result.message)
            }
        }
    }

    private fun loadExpense() {
        lifecycleScope.launch {
            val expense = viewModel.getExpenseById(expenseId) ?: return@launch
            binding.editExpenseCode.setText(expense.expenseId)
            expenseDate = expense.dateOfExpense
            binding.editExpenseDate.setText(expense.dateOfExpense)
            binding.editAmount.setText(expense.amount.toString())
            binding.spinnerCurrency.setSelection(findSpinnerPosition(R.array.expense_currency_options, expense.currency))
            binding.spinnerExpenseType.setSelection(findSpinnerPosition(R.array.expense_type_options, expense.typeOfExpense))
            binding.spinnerPaymentMethod.setSelection(findSpinnerPosition(R.array.expense_payment_method_options, expense.paymentMethod))
            binding.spinnerPaymentStatus.setSelection(findSpinnerPosition(R.array.expense_payment_status_options, expense.paymentStatus))
            binding.editClaimant.setText(expense.claimant)
            binding.editDescription.setText(expense.description)
            binding.editLocation.setText(expense.location)
            latitude = expense.latitude
            longitude = expense.longitude
            addressLabel = expense.address ?: expense.location
            locationLabel = expense.address ?: expense.location
            updateLocationState()
            if (!expense.location.isNullOrBlank()) {
                binding.editLocation.setText(expense.location)
            }
        }
    }

    private fun readExpenseFromForm(): Expense {
        return Expense(
            id = expenseId,
            projectId = projectId,
            expenseId = binding.editExpenseCode.textValue(),
            dateOfExpense = expenseDate,
            amount = binding.editAmount.textValue().toDoubleOrNull() ?: 0.0,
            currency = binding.spinnerCurrency.selectedItem?.toString().orEmpty(),
            typeOfExpense = binding.spinnerExpenseType.selectedItem?.toString().orEmpty(),
            paymentMethod = binding.spinnerPaymentMethod.selectedItem?.toString().orEmpty(),
            claimant = binding.editClaimant.textValue(),
            paymentStatus = binding.spinnerPaymentStatus.selectedItem?.toString().orEmpty(),
            description = binding.editDescription.textValue().takeIf { it.isNotBlank() },
            location = binding.editLocation.textValue().takeIf { it.isNotBlank() } ?: locationLabel,
            address = addressLabel ?: locationLabel,
            latitude = latitude,
            longitude = longitude
        )
    }

    private fun findSpinnerPosition(arrayResId: Int, value: String): Int {
        val options = resources.getStringArray(arrayResId)
        return options.indexOf(value).coerceAtLeast(0)
    }

    private fun buildExpenseSummary(expense: Expense): String {
        return buildString {
            appendLine(getString(R.string.expense_code_label) + ": " + expense.expenseId)
            appendLine(getString(R.string.expense_date_label) + ": " + expense.dateOfExpense)
            appendLine(getString(R.string.expense_amount_label) + ": " + expense.amount + " " + expense.currency)
            appendLine(getString(R.string.expense_type_label) + ": " + expense.typeOfExpense)
            appendLine(getString(R.string.expense_payment_method_label) + ": " + expense.paymentMethod)
            appendLine(getString(R.string.expense_claimant_label) + ": " + expense.claimant)
            appendLine(getString(R.string.expense_payment_status_label) + ": " + expense.paymentStatus)
            expense.description?.takeIf { it.isNotBlank() }?.let {
                appendLine(getString(R.string.expense_description_label) + ": " + it)
            }
            expense.location?.takeIf { it.isNotBlank() }?.let {
                appendLine(getString(R.string.expense_location_label) + ": " + it)
            }
        }.trim()
    }
}
