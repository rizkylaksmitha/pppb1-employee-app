package com.example.employeeapp

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.employeeapp.databinding.ActivityMainBinding
import com.example.employeeapp.model.EmployeeResponse
import com.example.employeeapp.network.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val apiClient = ApiClient.getInstance()

    private val employeeActivityResultLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            Toast.makeText(this, "Data Karyawan Diperbarui.", Toast.LENGTH_SHORT).show()
            getAllEmployee()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        getAllEmployee()

        binding.fabAdd.setOnClickListener {
            val intent = Intent(this, DetailEmployeeActivity::class.java)
            employeeActivityResultLauncher.launch(intent)
        }
    }

    private fun getAllEmployee() {
        val response = apiClient.getAllEmployee()

        response.enqueue(object : Callback<EmployeeResponse> {
            override fun onResponse(p0: Call<EmployeeResponse?>, response: Response<EmployeeResponse?>) {

                if (!response.isSuccessful) {
                    Toast.makeText(this@MainActivity, "HTTP ${response.code()}", Toast.LENGTH_SHORT).show()
                    return
                }

                val body = response.body()
                val employees = body?.data.orEmpty()

                if (employees.isEmpty()) {
                    Toast.makeText(this@MainActivity, "Data Employee Kosong", Toast.LENGTH_SHORT).show()
                    binding.lvEmployee.adapter = null
                    return
                }

                val names = employees.map { it.employeeName }

                val listAdapter = ArrayAdapter(
                    this@MainActivity,
                    android.R.layout.simple_list_item_1,
                    names
                )

                binding.lvEmployee.adapter = listAdapter

                binding.lvEmployee.onItemClickListener = AdapterView.OnItemClickListener { _, _, position, _, ->
                    val intent = Intent(this@MainActivity, DetailEmployeeActivity::class.java)

                    val id = employees[position].id
                    intent.putExtra("EXTRA_ID", id)

                    employeeActivityResultLauncher.launch(intent)
                }

            }

            override fun onFailure(p0: Call<EmployeeResponse?>, p1: Throwable) {
                Toast.makeText(this@MainActivity, "Get Employee Data Failed", Toast.LENGTH_SHORT).show()
            }
        })
    }
}