package com.example.alg_gestao_02.ui.contrato.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.alg_gestao_02.R
import com.example.alg_gestao_02.data.models.Contrato
import com.example.alg_gestao_02.utils.LogUtils
import java.text.NumberFormat
import java.util.*

/**
 * Adapter para a lista de contratos
 */
class ContratosAdapter(
    private var contratos: List<Contrato>,
    private val onItemClick: (Contrato) -> Unit,
    private val onMenuClick: (Contrato, View) -> Unit
) : RecyclerView.Adapter<ContratosAdapter.ContratoViewHolder>() {

    /**
     * ViewHolder para o item de contrato
     */
    inner class ContratoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvClienteNome: TextView = itemView.findViewById(R.id.tvClienteNome)
        private val tvContratoNumero: TextView = itemView.findViewById(R.id.tvContratoNumero)
        private val tvValorContrato: TextView = itemView.findViewById(R.id.tvValorContrato)
        private val tvDataEmissao: TextView = itemView.findViewById(R.id.tvDataEmissao)
        private val tvDataVencimento: TextView = itemView.findViewById(R.id.tvDataVencimento)
        private val tvLocalObra: TextView = itemView.findViewById(R.id.tvLocalObra)
        private val tvPeriodoContrato: TextView = itemView.findViewById(R.id.tvPeriodoContrato)
        private val ivMenuContrato: ImageView = itemView.findViewById(R.id.ivMenuContrato)
        private val ivStatusContrato: ImageView = itemView.findViewById(R.id.ivStatusContrato)
        private val tvStatusContratoCard: TextView = itemView.findViewById(R.id.tvStatusContratoCard)
        private val tvTagRenovado: TextView = itemView.findViewById(R.id.tvTagRenovado)
        private val tvStatusPagoCard: TextView = itemView.findViewById(R.id.tvStatusPagoCard)
        private val llEquipamentos: LinearLayout = itemView.findViewById(R.id.llEquipamentos)
        private val llMateriais: LinearLayout = itemView.findViewById(R.id.llMateriais)
        private val llMateriaisSection: LinearLayout = itemView.findViewById(R.id.llMateriaisSection)
        
        /**
         * Vincula os dados do contrato ao ViewHolder
         */
        fun bind(contrato: Contrato) {
            // Define o nome do cliente (limitado a 1 linha)
            val nomeCliente = contrato.resolverNomeCliente()
            tvClienteNome.text = nomeCliente
            
            // Define o número do contrato
            tvContratoNumero.text = "Contrato #${contrato.contratoNum}"
            
            // Define o valor do contrato usando a função getValorEfetivo() que considera todas as opções
            val valorExibido = contrato.getValorEfetivo()
            LogUtils.debug("ContratosAdapter", "Contrato #${contrato.contratoNum}: Valor efetivo: $valorExibido")
            tvValorContrato.text = NumberFormat.getCurrencyInstance(Locale("pt", "BR")).format(valorExibido)
            
            // Define a data de emissão
            tvDataEmissao.text = "Emissão: ${contrato.getDataEmissaoFormatada()}"
            
            // Define a data de vencimento
            tvDataVencimento.text = "Vencimento: ${contrato.getDataVencimentoFormatada()}"
            
            // Define o local da obra
            tvLocalObra.text = "Local: ${contrato.obraLocal}"
            
            // Define o período do contrato
            tvPeriodoContrato.text = "Período: ${contrato.contratoPeriodo}"
            
            // Popular equipamentos
            populateEquipamentos(contrato)

            // Popular materiais
            populateMateriais(contrato)
            
            // Define o status visual do contrato (assinado/não assinado) - ícone
            if (contrato.isAssinado()) {
                ivStatusContrato.setImageResource(R.drawable.ic_check_circle)
                ivStatusContrato.setColorFilter(itemView.context.getColor(R.color.success))
            } else {
                ivStatusContrato.setImageResource(R.drawable.ic_pending)
                ivStatusContrato.setColorFilter(itemView.context.getColor(R.color.warning))
            }
            
            // Define o status do contrato - Badge com texto
            // PAGO aparece como FATURADO + selo PAGO abaixo (spec 0009)
            val pago = contrato.isPago()
            val statusContrato = if (pago) com.example.alg_gestao_02.data.models.StatusContrato.FATURADO else contrato.getStatusContratoEnum()
            tvStatusContratoCard.text = "${statusContrato.getIcone()} ${statusContrato.descricao.uppercase()}"
            tvStatusContratoCard.setTextColor(android.graphics.Color.WHITE)
            tvStatusContratoCard.setBackgroundColor(statusContrato.getCor())
            tvStatusPagoCard.visibility = if (pago) View.VISIBLE else View.GONE
            if (pago) tvStatusPagoCard.setBackgroundColor(com.example.alg_gestao_02.data.models.StatusContrato.PAGO.getCor())

            if (contrato.isRenovado()) {
                tvTagRenovado.visibility = View.VISIBLE
                tvTagRenovado.text = "RENOVADO"
            } else {
                tvTagRenovado.visibility = View.GONE
            }
            
            // Configura o clique no item
            itemView.setOnClickListener {
                LogUtils.debug("ContratosAdapter", "Item clicado: Contrato #${contrato.contratoNum}")
                onItemClick(contrato)
            }
            
            // Configura o clique no menu
            ivMenuContrato.setOnClickListener { view ->
                LogUtils.debug("ContratosAdapter", "Menu clicado: Contrato #${contrato.contratoNum}")
                onMenuClick(contrato, view)
            }
        }
        
        /**
         * Popula a lista de equipamentos do contrato
         */
        private fun populateEquipamentos(contrato: Contrato) {
            // Limpar equipamentos existentes (exceto os exemplos)
            llEquipamentos.removeAllViews()
            
            val equipamentos = contrato.equipamentosParaExibicao
            val comDevolucao = equipamentos.count { (it.quantidadeDevolvida ?: 0) > 0 }
            if (comDevolucao > 0) {
                llEquipamentos.addView(TextView(itemView.context).apply {
                    text = "$comDevolucao de ${equipamentos.size} com devolução"
                    textSize = 9f
                    setTypeface(null, android.graphics.Typeface.BOLD)
                    setTextColor(itemView.context.getColor(R.color.warning_dark))
                    setBackgroundColor(itemView.context.getColor(R.color.circle_background_warning_light))
                    setPadding(16, 2, 16, 2)
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { bottomMargin = 6 }
                })
            }
            if (equipamentos.isNotEmpty()) {
                // Mostrar apenas os primeiros 2 equipamentos para manter o layout compacto
                val equipamentosParaMostrar = equipamentos.take(2)
                
                equipamentosParaMostrar.forEach { equipamento ->
                    val equipamentoView = createEquipamentoView(equipamento)
                    llEquipamentos.addView(equipamentoView)
                }
                
                // Se há mais de 2 equipamentos, mostrar indicador
                if (equipamentos.size > 2) {
                    val maisEquipamentosView = createMaisEquipamentosView(equipamentos.size - 2)
                    llEquipamentos.addView(maisEquipamentosView)
                }
            } else {
                // Se não há equipamentos ou é null, mostrar mensagem
                val semEquipamentosView = createSemEquipamentosView()
                llEquipamentos.addView(semEquipamentosView)
                
                // Log para debug
                LogUtils.debug("ContratosAdapter", "Contrato ${contrato.contratoNum}: sem equipamentos para exibir")
            }
        }
        
        /**
         * Cria uma view para um equipamento
         */
        private fun createEquipamentoView(equipamento: com.example.alg_gestao_02.data.models.EquipamentoContrato): View {
            val layout = LinearLayout(itemView.context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER_VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = 6 // 2dp em pixels
                }
            }
            
            // Bullet point
            val bullet = View(itemView.context).apply {
                layoutParams = LinearLayout.LayoutParams(9, 9).apply {
                    marginEnd = 18 // 6dp em pixels
                }
                setBackgroundResource(R.drawable.circle_background_primary)
                alpha = 0.6f
            }
            
            // Nome do equipamento (usa fallback p/ nome aninhado em equipamento.nomeEquip)
            val nomeEquipamento = TextView(itemView.context).apply {
                text = equipamento.nomeEquipamentoExibicao
                textSize = 10f
                setTextColor(itemView.context.getColor(R.color.text_primary))
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f // layout_weight = 1
                )
            }
            
            // Quantidade
            val quantidade = TextView(itemView.context).apply {
                text = "x${equipamento.quantidadeEquip}"
                textSize = 9f
                setTextColor(itemView.context.getColor(R.color.text_secondary))
                setTypeface(null, android.graphics.Typeface.BOLD)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    marginStart = 24 // 8dp em pixels
                }
            }
            
            layout.addView(bullet)
            layout.addView(nomeEquipamento)
            layout.addView(quantidade)

            // Devolvido (total ou parcial): linha laranja + selo, igual à lista de contratos da web
            val devolvida = equipamento.quantidadeDevolvida ?: 0
            if (devolvida > 0) {
                val ctx = itemView.context
                val total = devolvida >= equipamento.quantidadeEquip
                layout.setBackgroundColor(ctx.getColor(R.color.warning_light))
                layout.setPadding(8, 4, 8, 4)
                bullet.setBackgroundResource(R.drawable.circle_background_warning)
                bullet.alpha = 1f
                nomeEquipamento.setTextColor(ctx.getColor(R.color.warning_dark))
                if (total) {
                    nomeEquipamento.paintFlags = nomeEquipamento.paintFlags or android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
                }
                quantidade.setTextColor(ctx.getColor(R.color.warning_dark))
                val data = equipamento.dataDevolucaoEfetiva?.split("-")?.reversed()?.joinToString("/")
                layout.addView(TextView(ctx).apply {
                    text = if (total) "Devolvido${data?.let { " $it" } ?: ""}" else "Parcial: $devolvida de ${equipamento.quantidadeEquip}"
                    textSize = 8f
                    setTypeface(null, android.graphics.Typeface.BOLD)
                    setTextColor(if (total) android.graphics.Color.WHITE else ctx.getColor(R.color.warning_dark))
                    setBackgroundColor(ctx.getColor(if (total) R.color.warning else R.color.circle_background_warning_light))
                    setPadding(12, 2, 12, 2)
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { marginStart = 12 }
                })
            }

            return layout
        }
        
        /**
         * Cria uma view para indicar mais equipamentos
         */
        private fun createMaisEquipamentosView(quantidade: Int): View {
            val layout = LinearLayout(itemView.context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER_VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = 6 // 2dp em pixels
                }
            }
            
            // Bullet point
            val bullet = View(itemView.context).apply {
                layoutParams = LinearLayout.LayoutParams(9, 9).apply {
                    marginEnd = 18 // 6dp em pixels
                }
                setBackgroundResource(R.drawable.circle_background_primary)
                alpha = 0.6f
            }
            
            val maisEquipamentos = TextView(itemView.context).apply {
                text = "+ $quantidade equipamentos"
                textSize = 9f
                setTextColor(itemView.context.getColor(R.color.primary_color))
                setTypeface(null, android.graphics.Typeface.ITALIC)
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f // layout_weight = 1
                )
            }
            
            layout.addView(bullet)
            layout.addView(maisEquipamentos)
            return layout
        }
        
        /**
         * Cria uma view para quando não há equipamentos
         */
        private fun createSemEquipamentosView(): View {
            val layout = LinearLayout(itemView.context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER_VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = 6 // 2dp em pixels
                }
            }
            
            // Bullet point
            val bullet = View(itemView.context).apply {
                layoutParams = LinearLayout.LayoutParams(9, 9).apply {
                    marginEnd = 18 // 6dp em pixels
                }
                setBackgroundResource(R.drawable.circle_background_primary)
                alpha = 0.6f
            }
            
            val semEquipamentos = TextView(itemView.context).apply {
                text = "Nenhum equipamento"
                textSize = 9f
                setTextColor(itemView.context.getColor(R.color.text_secondary))
                setTypeface(null, android.graphics.Typeface.ITALIC)
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f // layout_weight = 1
                )
            }
            
            layout.addView(bullet)
            layout.addView(semEquipamentos)
            return layout
        }

        /**
         * Popula a lista de materiais do contrato.
         * Oculta toda a seção quando não há materiais.
         */
        private fun populateMateriais(contrato: Contrato) {
            llMateriais.removeAllViews()

            val materiais = contrato.materiaisParaExibicao
            if (materiais.isEmpty()) {
                llMateriaisSection.visibility = View.GONE
                return
            }

            llMateriaisSection.visibility = View.VISIBLE

            // Mostrar apenas os primeiros 2 materiais para manter o layout compacto
            val materiaisParaMostrar = materiais.take(2)
            materiaisParaMostrar.forEach { material ->
                llMateriais.addView(createMaterialView(material))
            }

            // Se há mais de 2 materiais, mostrar indicador
            if (materiais.size > 2) {
                llMateriais.addView(createMaisMateriaisView(materiais.size - 2))
            }
        }

        /**
         * Cria uma view para um material (mesmo estilo visual dos equipamentos)
         */
        private fun createMaterialView(material: com.example.alg_gestao_02.data.models.MaterialContrato): View {
            val layout = LinearLayout(itemView.context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER_VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = 6 // 2dp em pixels
                }
            }

            // Bullet point
            val bullet = View(itemView.context).apply {
                layoutParams = LinearLayout.LayoutParams(9, 9).apply {
                    marginEnd = 18 // 6dp em pixels
                }
                setBackgroundResource(R.drawable.circle_background_primary)
                alpha = 0.6f
            }

            // Nome do material
            val nomeMaterial = TextView(itemView.context).apply {
                text = material.nomeMaterialExibicao
                textSize = 10f
                setTextColor(itemView.context.getColor(R.color.text_primary))
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f // layout_weight = 1
                )
            }

            // Quantidade
            val quantidade = TextView(itemView.context).apply {
                text = "x${material.quantidade}"
                textSize = 9f
                setTextColor(itemView.context.getColor(R.color.text_secondary))
                setTypeface(null, android.graphics.Typeface.BOLD)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    marginStart = 24 // 8dp em pixels
                }
            }

            layout.addView(bullet)
            layout.addView(nomeMaterial)
            layout.addView(quantidade)

            return layout
        }

        /**
         * Cria uma view para indicar mais materiais
         */
        private fun createMaisMateriaisView(quantidade: Int): View {
            val layout = LinearLayout(itemView.context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER_VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = 6 // 2dp em pixels
                }
            }

            // Bullet point
            val bullet = View(itemView.context).apply {
                layoutParams = LinearLayout.LayoutParams(9, 9).apply {
                    marginEnd = 18 // 6dp em pixels
                }
                setBackgroundResource(R.drawable.circle_background_primary)
                alpha = 0.6f
            }

            val maisMateriais = TextView(itemView.context).apply {
                text = "+ $quantidade materiais"
                textSize = 9f
                setTextColor(itemView.context.getColor(R.color.primary_color))
                setTypeface(null, android.graphics.Typeface.ITALIC)
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f // layout_weight = 1
                )
            }

            layout.addView(bullet)
            layout.addView(maisMateriais)
            return layout
        }
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContratoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_contrato, parent, false)
        return ContratoViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: ContratoViewHolder, position: Int) {
        LogUtils.debug("ContratosAdapter", "onBindViewHolder: posição $position, total contratos: ${contratos.size}")
        if (position < contratos.size) {
            holder.bind(contratos[position])
            LogUtils.debug("ContratosAdapter", "ViewHolder bind executado para posição $position")
        } else {
            LogUtils.error("ContratosAdapter", "Posição $position fora do range (${contratos.size})")
        }
    }
    
    override fun getItemCount(): Int = contratos.size
    
    /**
     * Atualiza a lista de contratos do adapter
     */
    fun updateContratos(newContratos: List<Contrato>) {
        LogUtils.debug("ContratosAdapter", "updateContratos chamado com ${newContratos.size} contratos")
        this.contratos = newContratos
        LogUtils.debug("ContratosAdapter", "Lista de contratos atualizada, chamando notifyDataSetChanged()")
        notifyDataSetChanged()
        LogUtils.debug("ContratosAdapter", "notifyDataSetChanged() executado")
    }
    
    /**
     * Alias para updateContratos para compatibilidade com ClientDetailsFragment
     */
    fun updateData(newContratos: List<Contrato>) {
        updateContratos(newContratos)
    }
} 
