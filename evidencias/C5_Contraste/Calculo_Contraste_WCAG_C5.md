# Anexo C5: Cálculo de Contraste con Procedimiento (WCAG 2.1)

## 1. Fórmula oficial WCAG 2.1

### Luminancia relativa ($L$)

Para cada canal sRGB ($R_{8bit}, G_{8bit}, B_{8bit} \in [0, 255]$):

$$C_{sRGB} = \frac{C_{8bit}}{255}$$

$$C_{lin} = \begin{cases} \dfrac{C_{sRGB}}{12.92} & \text{si } C_{sRGB} \le 0.03928 \\ \left(\dfrac{C_{sRGB} + 0.055}{1.055}\right)^{2.4} & \text{si } C_{sRGB} > 0.03928 \end{cases}$$

$$L = 0.2126 \cdot R_{lin} + 0.7152 \cdot G_{lin} + 0.0722 \cdot B_{lin}$$ s

### Razón de contraste ($CR$)

Siendo $L_1$ la luminancia relativa del color más claro y $L_2$ la del color más oscuro:

$$CR = \frac{L_1 + 0.05}{L_2 + 0.05}$$

### Umbrales WCAG 2.1 Nivel AA

- **Texto normal:** $\ge 4.5:1$ (AAA: $\ge 7.0:1$)
- **Texto grande** ($\ge 18\text{ pt}$ o $\ge 14\text{ pt}$ negrita): $\ge 3.0:1$ (AAA: $\ge 4.5:1$)
- **Componentes de interfaz de usuario y objetos gráficos:** $\ge 3.0:1$

---

## 2. Medición paso a paso sobre colores reales de `Theme.kt`

### Par 1 — Texto normal principal (Modo Estándar Claro)

- **Primer plano (`onBackground`):** `#0F172A` $\rightarrow \text{RGB}(15, 23, 42)$
  - $R_{sRGB} = 15/255 = 0.05882 \rightarrow R_{lin} = ((0.05882 + 0.055)/1.055)^{2.4} = 0.00478$
  - $G_{sRGB} = 23/255 = 0.09020 \rightarrow G_{lin} = ((0.09020 + 0.055)/1.055)^{2.4} = 0.00857$
  - $B_{sRGB} = 42/255 = 0.16471 \rightarrow B_{lin} = ((0.16471 + 0.055)/1.055)^{2.4} = 0.02315$
  - $L_{2} = 0.2126(0.00478) + 0.7152(0.00857) + 0.0722(0.02315) = 0.00882$
- **Fondo (`background`):** `#F1F5F9` $\rightarrow \text{RGB}(241, 245, 249)$
  - $R_{sRGB} = 241/255 = 0.94510 \rightarrow R_{lin} = 0.87962$
  - $G_{sRGB} = 245/255 = 0.96078 \rightarrow G_{lin} = 0.91310$
  - $B_{sRGB} = 249/255 = 0.97647 \rightarrow B_{lin} = 0.94731$
  - $L_{1} = 0.2126(0.87962) + 0.7152(0.91310) + 0.0722(0.94731) = 0.90845$
- **Cálculo:**
  $$CR = \frac{0.90845 + 0.05}{0.00882 + 0.05} = \frac{0.95845}{0.05882} = \mathbf{16.30:1}$$
- **Resultado:** **Cumple AA ($\ge 4.5:1$) y AAA ($\ge 7.0:1$).**

---

### Par 2 — Texto normal secundario (Modo Estándar Claro)

- **Primer plano (`onSurfaceVariant`):** `#64748B` $\rightarrow \text{RGB}(100, 116, 139)$
  - $R_{lin} = 0.12744$, $G_{lin} = 0.17465$, $B_{lin} = 0.25818$
  - $L_{2} = 0.2126(0.12744) + 0.7152(0.17465) + 0.0722(0.25818) = 0.17064$
- **Fondo (`surface`):** `#FFFFFF` $\rightarrow \text{RGB}(255, 255, 255)$
  - $R_{lin} = 1.00000$, $G_{lin} = 1.00000$, $B_{lin} = 1.00000$
  - $L_{1} = 1.00000$
- **Cálculo:**
  $$CR = \frac{1.00000 + 0.05}{0.17064 + 0.05} = \frac{1.05000}{0.22064} = \mathbf{4.76:1}$$
- **Resultado:** **Cumple AA ($\ge 4.5:1$)** para texto normal.

---

### Par 3 — Texto grande / Etiqueta en Botón Primario (Modo Estándar Claro)

- **Primer plano (`onPrimary`):** `#FFFFFF` $\rightarrow L_{1} = 1.00000$
- **Fondo (`primary`):** `#0284C7` $\rightarrow \text{RGB}(2, 132, 199)$
  - $R_{sRGB} = 2/255 = 0.00784 \le 0.03928 \rightarrow R_{lin} = 0.00784 / 12.92 = 0.00061$
  - $G_{sRGB} = 132/255 = 0.51765 \rightarrow G_{lin} = 0.23074$
  - $B_{sRGB} = 199/255 = 0.78039 \rightarrow B_{lin} = 0.57112$
  - $L_{2} = 0.2126(0.00061) + 0.7152(0.23074) + 0.0722(0.57112) = 0.20639$
- **Cálculo:**
  $$CR = \frac{1.00000 + 0.05}{0.20639 + 0.05} = \frac{1.05000}{0.25639} = \mathbf{4.10:1}$$
- **Resultado:** **Cumple AA para texto grande ($\ge 3.0:1$)** en botones con texto en negrita/grande. _(Nota de auditoría: para texto normal $< 18\text{ pt}$ se recomienda oscurecer `#0284C7` a `#0369A1` para superar $4.5:1$)._

---

### Par 4 — Componente de Interfaz / Borde y Foco (Modo Alto Contraste)

- **Primer plano (`primary` / `outline`):** `#FFEA00` $\rightarrow \text{RGB}(255, 234, 0)$
  - $R_{lin} = 1.00000$, $G_{lin} = 0.82279$, $B_{lin} = 0.00000$
  - $L_{1} = 0.2126(1.00000) + 0.7152(0.82279) + 0.0722(0.00000) = 0.80106$
- **Fondo (`background`):** `#000000` $\rightarrow L_{2} = 0.00000$
- **Cálculo:**
  $$CR = \frac{0.80106 + 0.05}{0.00000 + 0.05} = \frac{0.85106}{0.05000} = \mathbf{17.02:1}$$
- **Resultado:** **Cumple AA ($\ge 3.0:1$) y AAA ampliamente.**

---

### Par 5 — Componente de Interfaz (Modo Estándar Claro)

- **Primer plano (`primary`):** `#0284C7` $\rightarrow L_{2} = 0.20639$
- **Fondo (`surface`):** `#FFFFFF` $\rightarrow L_{1} = 1.00000$
- **Cálculo:**
  $$CR = \frac{1.05000}{0.25639} = \mathbf{4.10:1}$$
- **Resultado:** **Cumple AA para componentes de interfaz de usuario ($\ge 3.0:1$).**
