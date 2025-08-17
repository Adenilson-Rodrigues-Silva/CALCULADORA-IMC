package com.example.calculadoraimc

import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.graphics.Color
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.cardview.widget.CardView
import android.widget.Toast
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry

class MainActivity : AppCompatActivity() {

    private lateinit var pieChart: PieChart  // variável da classe

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Inicializa o PieChart
        pieChart = findViewById(R.id.pieChartIMC)
        configurarPieChart() // chama para preparar as fatias

        val etPeso = findViewById<EditText>(R.id.etPeso)
        val etAltura = findViewById<EditText>(R.id.etAltura)
        val btnCalcular = findViewById<Button>(R.id.btnCalcular)
        val tvResultado = findViewById<TextView>(R.id.tvResultado)
        val tvClassificacao = findViewById<TextView>(R.id.tvClassificacao)
        val cardResultado = findViewById<CardView>(R.id.cardResultado)
        val tvPesoIdeal = findViewById<TextView>(R.id.tvPesoIdeal)

        btnCalcular.setOnClickListener {

            val alturaStr = etAltura.text.toString()
            val pesoStr = etPeso.text.toString()

            if (alturaStr.isEmpty() || pesoStr.isEmpty()) {
                Toast.makeText(this, "Preencha todos os campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val alturaCm = alturaStr.toFloat()
            val alturaM = alturaCm / 100
            val peso = pesoStr.toFloat()

            val pesoIdeal = 22 * (alturaM * alturaM)
            val pesoIdealFormatado = String.format("%.1f", pesoIdeal)
            tvPesoIdeal.text = "Peso ideal: $pesoIdealFormatado kg"

            val imc = peso / (alturaM * alturaM)
            val imcFormatado = String.format("%.2f", imc)

            // Highlight da fatia correta
            when {
                imc < 18.5 -> pieChart.highlightValue(0f, 0)
                imc < 25 -> pieChart.highlightValue(1f, 0)
                imc < 30 -> pieChart.highlightValue(2f, 0)
                else -> pieChart.highlightValue(3f, 0)
            }

            pieChart.animateY(800) // animação do gráfico

            // Classificação e cores
            val (classificacao, corCard, corTexto) = when {
                imc < 18.5 -> Triple("Abaixo do peso", Color.parseColor("#F39C12"), Color.WHITE)
                imc < 25 -> Triple("Normal", Color.parseColor("#27AE60"), Color.WHITE)
                imc < 30 -> Triple("Sobrepeso", Color.parseColor("#F1C40F"), Color.BLACK)
                else -> Triple("Obesidade", Color.parseColor("#E74C3C"), Color.WHITE)
            }

            tvResultado.text = "IMC: $imcFormatado"
            tvClassificacao.text = classificacao
            tvResultado.setTextColor(corTexto)
            tvClassificacao.setTextColor(corTexto)
            cardResultado.setCardBackgroundColor(corCard)

            // Mostrar Card com animação fade-in
            cardResultado.visibility = View.VISIBLE
            ObjectAnimator.ofFloat(cardResultado, "alpha", 0f, 1f).apply {
                duration = 600
                start()
            }

            ObjectAnimator.ofFloat(tvResultado, "alpha", 0f, 1f).apply { duration = 800; start() }
            ObjectAnimator.ofFloat(tvClassificacao, "alpha", 0f, 1f).apply { duration = 1000; start() }
            ObjectAnimator.ofFloat(tvPesoIdeal, "alpha", 0f, 1f).apply { duration = 1000; start() }

            val scaleX = PropertyValuesHolder.ofFloat("scaleX", 0.95f, 1f)
            val scaleY = PropertyValuesHolder.ofFloat("scaleY", 0.95f, 1f)
            ObjectAnimator.ofPropertyValuesHolder(btnCalcular, scaleX, scaleY).apply {
                duration = 300
                start()
            }
        }
    }

    private fun configurarPieChart() {
        val entries = ArrayList<PieEntry>()
        entries.add(PieEntry(18.5f, "Abaixo do peso"))
        entries.add(PieEntry(6.5f, "Normal"))
        entries.add(PieEntry(5f, "Sobrepeso"))
        entries.add(PieEntry(10f, "Obesidade"))

        val dataSet = PieDataSet(entries, "")
        dataSet.colors = listOf(
            Color.parseColor("#F39C12"),
            Color.parseColor("#27AE60"),
            Color.parseColor("#F1C40F"),
            Color.parseColor("#E74C3C")
        )
        dataSet.setDrawValues(false)

        val data = PieData(dataSet)
        pieChart.data = data
        pieChart.centerText = "IMC"
        pieChart.setCenterTextSize(18f)
        pieChart.setUsePercentValues(false)
        pieChart.description.isEnabled = false
        pieChart.legend.isEnabled = false
        pieChart.invalidate()
    }
}
