package com.example.employeeapp.model

import com.google.gson.annotations.SerializedName

data class Employee(
    @SerializedName("id")
    val id: Int? = null,

    @SerializedName("employee_name")
    val employeeName: String,

    @SerializedName("employee_salary")
    val employeeSalary: Int,

    @SerializedName("employee_age")
    val employeeAge: Int,

    @SerializedName("profile_image")
    val profileImage: String = ""
)