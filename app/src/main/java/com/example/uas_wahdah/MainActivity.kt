package com.example.uas_wahdah

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.uas_wahdah.adapter.IncidentAdapter
import com.example.uas_wahdah.databinding.ActivityMainBinding
import com.example.uas_wahdah.model.Incident
import com.example.uas_wahdah.network.IncidentResponse
import com.example.uas_wahdah.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: IncidentAdapter
    private val list = mutableListOf<Incident>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = IncidentAdapter(this, list) { incident ->
            val i = Intent(this, AddEditActivity::class.java)
            i.putExtra("incident", incident)
            startActivityForResult(i, 100)
        }

        binding.rvIncidents.layoutManager = LinearLayoutManager(this)
        binding.rvIncidents.adapter = adapter

        binding.btnAdd.setOnClickListener {
            startActivityForResult(Intent(this, AddEditActivity::class.java), 100)
        }

        loadData()
    }

    fun loadData() {
        RetrofitClient.instance.getIncidents().enqueue(object : Callback<IncidentResponse> {
            override fun onResponse(call: Call<IncidentResponse>, response: Response<IncidentResponse>) {
                if (response.isSuccessful) {
                    list.clear()
                    list.addAll(response.body()?.data ?: emptyList())
                    adapter.notifyDataSetChanged()
                }
            }

            override fun onFailure(call: Call<IncidentResponse>, t: Throwable) {
                Toast.makeText(this@MainActivity, "Server error", Toast.LENGTH_SHORT).show()
            }
        })
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == RESULT_OK) {
            loadData()
        }
    }
}
