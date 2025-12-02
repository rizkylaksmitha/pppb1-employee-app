package com.example.employeeapp.network

import com.example.employeeapp.model.Employee
import com.example.employeeapp.model.EmployeeDetailResponse
import com.example.employeeapp.model.EmployeeResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {
    //digunakan karena kita mau call API dengan URL = Base_URL + "/employees"
    @GET("employees")
    fun getAllEmployee(): Call<EmployeeResponse>

    //handle call API untuk detail employee
    //url = BASE_URL + "employee/{id}
    @GET("employee/{id}")
    fun getAllEmployeeDetail(
        @Path("id") id: Int
    ): Call<EmployeeDetailResponse>

    @POST("employees")
    fun createEmployee(
        @Body employee: Employee
    ): Call<EmployeeDetailResponse>

    @PATCH("employee/{id}")
    fun updateEmployee(
        @Path("id") id: Int,
        @Body employee: Employee
    ): Call<EmployeeDetailResponse>

    @DELETE("employee/{id}")
    fun deleteEmployee(
        @Path("id") id: Int
    ): Call<Void>
}