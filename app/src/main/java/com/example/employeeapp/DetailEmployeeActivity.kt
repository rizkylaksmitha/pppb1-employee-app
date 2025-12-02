package com.example.employeeapp

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.employeeapp.databinding.ActivityDetailEmployeeBinding
import com.example.employeeapp.model.Employee
import com.example.employeeapp.model.EmployeeDetailResponse
import com.example.employeeapp.network.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class DetailEmployeeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailEmployeeBinding
    private val apiClient = ApiClient.getInstance()
    private var employeeId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDetailEmployeeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        employeeId = intent.getIntExtra("EXTRA_ID", -1)

        if (employeeId != -1) {
            getEmployeeDetail(employeeId)
        }

        setupSaveButton()

        setupDeleteButton()
    }

    private fun getEmployeeDetail(id: Int) {
        val response = apiClient.getAllEmployeeDetail(id)

        response.enqueue(object : Callback<EmployeeDetailResponse> {
            override fun onResponse(
                p0: Call<EmployeeDetailResponse?>,
                response: Response<EmployeeDetailResponse?>
            ) {
                if (!response.isSuccessful) {
                    Toast.makeText(
                        this@DetailEmployeeActivity,
                        "Gagal Ambil Data: HTTP ${response.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                    return
                }

                val body = response.body()
                val employee = body?.data

                binding.txtName.setText(employee?.employeeName.toString())
                binding.txtSalary.setText(employee?.employeeSalary.toString())
                binding.txtAge.setText(employee?.employeeAge.toString())
            }

            override fun onFailure(p0: Call<EmployeeDetailResponse?>, p1: Throwable) {
                Toast.makeText(
                    this@DetailEmployeeActivity,
                    "Gagal Ambil Data: Error Jaringan",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    private fun setupSaveButton() {
        binding.btnSave.setOnClickListener {
            val name = binding.txtName.text.toString()
            val salary = binding.txtSalary.text.toString().toIntOrNull()
            val age = binding.txtAge.text.toString().toIntOrNull()

            if (name.isBlank() || salary == null || age == null) {
                Toast.makeText(this, "Semua field harus diisi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val employeeData = Employee(
                employeeName = name,
                employeeSalary = salary,
                employeeAge = age
            )

            if (employeeId == -1) {
                createEmployee(employeeData)
            } else {
                updateEmployee(employeeId, employeeData)
            }
        }
    }

    private fun createEmployee(employee: Employee) {
        apiClient.createEmployee(employee).enqueue(object : Callback<EmployeeDetailResponse> {
            override fun onResponse(call: Call<EmployeeDetailResponse>, response: Response<EmployeeDetailResponse>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@DetailEmployeeActivity, "Karyawan berhasil dibuat!", Toast.LENGTH_SHORT).show()
                    setResult(RESULT_OK)
                    finish()
                } else {
                    Toast.makeText(this@DetailEmployeeActivity, "Gagal CREATE: HTTP ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            }
            override fun onFailure(call: Call<EmployeeDetailResponse>, t: Throwable) {
                Toast.makeText(this@DetailEmployeeActivity, "Gagal CREATE: Error Jaringan ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun updateEmployee(id: Int, employee: Employee) {
        apiClient.updateEmployee(id, employee).enqueue(object : Callback<EmployeeDetailResponse> {
            override fun onResponse(call: Call<EmployeeDetailResponse>, response: Response<EmployeeDetailResponse>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@DetailEmployeeActivity, "Karyawan ID $id berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                    setResult(RESULT_OK)
                    finish()
                } else {
                    Toast.makeText(this@DetailEmployeeActivity, "Gagal UPDATE: HTTP ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            }
            override fun onFailure(call: Call<EmployeeDetailResponse>, t: Throwable) {
                Toast.makeText(this@DetailEmployeeActivity, "Gagal UPDATE: Error Jaringan ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun setupDeleteButton() {
        if (employeeId == -1) {
            binding.btnDelete.visibility = View.GONE
            return
        }

        binding.btnDelete.visibility = View.VISIBLE

        binding.btnDelete.setOnClickListener {
            deleteEmployee(employeeId)
        }
    }

    private fun deleteEmployee(id: Int) {
        apiClient.deleteEmployee(id).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@DetailEmployeeActivity, "Karyawan ID $id berhasil dihapus!", Toast.LENGTH_SHORT).show()
                    setResult(RESULT_OK)
                    finish()
                } else {
                    Toast.makeText(this@DetailEmployeeActivity, "Gagal DELETE: HTTP ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            }
            override fun onFailure(call: Call<Void>, t: Throwable) {
                Toast.makeText(this@DetailEmployeeActivity, "Gagal DELETE: Error Jaringan ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}