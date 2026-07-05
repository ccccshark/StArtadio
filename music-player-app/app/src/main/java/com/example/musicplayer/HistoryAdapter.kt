package com.example.musicplayer

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class HistoryAdapter(
    private val songs: MutableList<Song>,
    private val onDelete: ((Song) -> Unit)? = null
) : RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder>() {
    class HistoryViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.historyTitle)
        val subtitle: TextView = view.findViewById(R.id.historySubtitle)
        val deleteButton: View = view.findViewById(R.id.deleteButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_history, parent, false)
        return HistoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        val song = songs[position]
        holder.title.text = song.title
        holder.subtitle.text = "${song.artist} · ${song.source}"
        holder.deleteButton.visibility = if (onDelete != null) View.VISIBLE else View.GONE
        holder.itemView.setOnLongClickListener {
            if (onDelete != null) {
                onDelete?.invoke(song)
                val index = holder.bindingAdapterPosition
                if (index != RecyclerView.NO_POSITION) {
                    songs.removeAt(index)
                    notifyItemRemoved(index)
                }
            }
            true
        }
        holder.deleteButton.setOnClickListener {
            onDelete?.invoke(song)
            val index = holder.bindingAdapterPosition
            if (index != RecyclerView.NO_POSITION) {
                songs.removeAt(index)
                notifyItemRemoved(index)
            }
        }
    }

    override fun getItemCount(): Int = songs.size
}
