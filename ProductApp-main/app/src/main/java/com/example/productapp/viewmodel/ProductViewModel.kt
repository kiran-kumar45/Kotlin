
package com.example.productapp.viewmodel

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.productapp.model.Product
import com.example.productapp.repository.ProductRepository
import kotlinx.coroutines.launch
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class ProductViewModel(private val context: Context): ViewModel(){

    private val repository = ProductRepository()
    private val prefs = context.getSharedPreferences("products_pref", Context.MODE_PRIVATE)
    private val gson = Gson()

    var productList = mutableStateListOf<Product>()

    init{
        loadProducts()
    }

    fun fetchProducts(){
        viewModelScope.launch {
            try{
                val result = repository.getProducts()
                productList.clear()
                productList.addAll(result)
                saveProducts()
            }catch (e:Exception){
                e.printStackTrace()
            }
        }
    }

    fun addProduct(product:Product){
        productList.add(product)
        saveProducts()
    }

    fun deleteProduct(product: Product){
        productList.remove(product)
        saveProducts()
    }

    private fun saveProducts(){
        val json = gson.toJson(productList.toList())
        prefs.edit().putString("products_json", json).apply()
    }

    private fun loadProducts(){
        val json = prefs.getString("products_json", null)
        if(json!=null){
            val type = object: TypeToken<List<Product>>(){}.type
            val list: List<Product> = gson.fromJson(json,type)
            productList.addAll(list)
        }
    }
}
