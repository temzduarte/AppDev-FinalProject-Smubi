//package com.example.login
//
//import android.view.LayoutInflater
//import android.view.View
//import android.view.ViewGroup
//import android.widget.TextView
//import androidx.recyclerview.widget.RecyclerView
//
//// Adapter para sa student sample records.
//class StudentAdapter(
//    private val students: ArrayList<HashMap<String, String>>
//) : RecyclerView.Adapter<StudentAdapter.StudentViewHolder>() {
//
//    // Hold references sa name at section views.
//    class StudentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
//        val tvStudentName: TextView = itemView.findViewById(R.id.tvStudentName)
//        val tvStudentSection: TextView = itemView.findViewById(R.id.tvStudentSection)
//    }
//
//    // Inflate yung student item layout.
//    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StudentViewHolder {
//        val view = LayoutInflater.from(parent.context)
//            .inflate(R.layout.item_student, parent, false)
//        return StudentViewHolder(view)
//    }
//
//    // Bind the current student data to the row.
//    override fun onBindViewHolder(holder: StudentViewHolder, position: Int) {
//        val student = students[position]
//        holder.tvStudentName.text = student["name"] ?: ""
//        holder.tvStudentSection.text = student["section"] ?: ""
//    }
//
//    // Return total number of student records.
//    override fun getItemCount(): Int = students.size
//}
