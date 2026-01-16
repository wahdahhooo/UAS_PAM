package com.example.uas_wahdah.adapter

import android.app.AlertDialog
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.uas_wahdah.MainActivity
import com.example.uas_wahdah.databinding.ItemIncidentBinding
import com.example.uas_wahdah.model.Incident
import com.example.uas_wahdah.network.RetrofitClient
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class IncidentAdapter(
    private val context: Context,
    private val list: MutableList<Incident>,
    private val onEdit: (Incident) -> Unit
) : RecyclerView.Adapter<IncidentAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemIncidentBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemIncidentBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val incident = list[position]

        holder.binding.tvTitle.text = incident.title
        holder.binding.tvCategory.text = incident.category
        holder.binding.tvDate.text = incident.date

        Glide.with(context)
            .load(incident.imagePath)
            .into(holder.binding.ivScreenshot)

        holder.binding.root.setOnClickListener { onEdit(incident) }

        holder.binding.root.setOnLongClickListener {
            AlertDialog.Builder(context)
                .setTitle("Hapus")
                .setMessage("Yakin ingin menghapus?")
                .setPositiveButton("Ya") { _, _ ->
                    RetrofitClient.instance.deleteIncident(incident.id.toString())
                        .enqueue(object : Callback<ResponseBody> {
                            override fun onResponse(
                                call: Call<ResponseBody>,
                                response: Response<ResponseBody>
                            ) {
                                Toast.makeText(context, "Terhapus", Toast.LENGTH_SHORT).show()

                                val pos = holder.adapterPosition
                                if (pos != RecyclerView.NO_POSITION) {
                                    list.removeAt(pos)
                                    notifyItemRemoved(pos)
                                }
                            }

                                override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                                Toast.makeText(context, "Gagal hapus", Toast.LENGTH_SHORT).show()
                            }
                        })
                }
                .setNegativeButton("Batal", null)
                .show()
            true
        }
    }
}
