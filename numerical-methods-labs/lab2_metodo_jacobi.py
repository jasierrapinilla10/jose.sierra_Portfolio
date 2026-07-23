
import numpy as np
import pandas as pd
import tkinter as tk
from tkinter import ttk, filedialog
import matplotlib.pyplot as plt
from matplotlib.backends.backend_tkagg import FigureCanvasTkAgg

def jacobi(A, b, tol=1e-10, maxiter=100):
    n = len(b)
    x = np.zeros(n)
    historial = []
    errores_max = []
    for _ in range(maxiter):
        x_new = np.zeros(n)
        for i in range(n):
            s = sum(A[i][j] * x[j] for j in range(n) if j != i)
            x_new[i] = (b[i] - s) / A[i][i]
        error = np.max(np.abs(x_new - x))
        errores_max.append(error)
        historial.append(x_new.copy())
        if error < tol:
            break
        x = x_new
    return np.array(historial), errores_max, x

def gauss_seidel(A, b, tol=1e-10, maxiter=100):
    n = len(b)
    x = np.zeros(n)
    historial = []
    errores_max = []
    for _ in range(maxiter):
        x_new = x.copy()
        for i in range(n):
            s1 = sum(A[i][j] * x_new[j] for j in range(i))
            s2 = sum(A[i][j] * x[j] for j in range(i+1, n))
            x_new[i] = (b[i] - s1 - s2) / A[i][i]
        error = np.max(np.abs(x_new - x))
        errores_max.append(error)
        historial.append(x_new.copy())
        if error < tol:
            break
        x = x_new
    return np.array(historial), errores_max, x

def doolittle(A, b):
    n = len(A)
    L = np.zeros((n,n))
    U = np.zeros((n,n))
    for i in range(n):
        for k in range(i, n):
            U[i][k] = A[i][k] - sum(L[i][j] * U[j][k] for j in range(i))
        for k in range(i, n):
            if i == k:
                L[i][i] = 1
            else:
                L[k][i] = (A[k][i] - sum(L[k][j] * U[j][i] for j in range(i))) / U[i][i]
    y = np.zeros(n)
    for i in range(n):
        y[i] = b[i] - sum(L[i][j] * y[j] for j in range(i))
    x = np.zeros(n)
    for i in range(n-1, -1, -1):
        x[i] = (y[i] - sum(U[i][j] * x[j] for j in range(i+1, n))) / U[i][i]
    return L, U, y, x

def ejecutar_metodo(tabla, fig, canvas, metodo_nombre, resultado_label):
    archivo = filedialog.askopenfilename(filetypes=[("CSV files", "*.csv")])
    if archivo:
        df = pd.read_csv(archivo, header=0)
        df = df.apply(pd.to_numeric, errors='coerce')
        df.dropna(inplace=True)

        A = df.iloc[:, :-1].values
        b = df.iloc[:, -1].values

        tabla.delete(*tabla.get_children())
        fig.clear()

        if metodo_nombre == "Jacobi":
            historial, errores_max, x = jacobi(A, b)
        elif metodo_nombre == "Gauss-Seidel":
            historial, errores_max, x = gauss_seidel(A, b)
        else:
            L, U, y, x = doolittle(A, b)
            historial = [x]
            errores_max = []
            ax = fig.add_subplot(111)
            ax.axis('off')
            contenido = (
                "Matriz L:\n" + str(np.round(L, 4)) + "\n\n" +
                "Matriz U:\n" + str(np.round(U, 4)) + "\n\n" +
                "Vector y:\n" + str(np.round(y, 4))
            )
            ax.text(0, 1, contenido, fontsize=8, va='top', ha='left', family='monospace', transform=ax.transAxes)

        for i, fila in enumerate(historial[:15]):
            tabla.insert("", "end", values=[i+1] + [f"{v:.4f}" for v in fila])

        if errores_max:
            ax = fig.add_subplot(111)
            ax.plot(errores_max, marker='o')
            ax.set_title(f"Convergencia {metodo_nombre}")
            ax.set_xlabel("Iteración")
            ax.set_ylabel("Error máximo")
            ax.grid(True)

        resultado_label.config(text="Resultado final: " + str(np.round(x, 4)))
        fig.tight_layout()
        canvas.draw()

root = tk.Tk()
root.title("Métodos Numéricos - Sistemas de Ecuaciones")

notebook = ttk.Notebook(root)
notebook.pack(fill='both', expand=True)

for metodo in ["Jacobi", "Gauss-Seidel", "Doolittle"]:
    frame = ttk.Frame(notebook)
    notebook.add(frame, text=metodo)

    tabla = ttk.Treeview(frame, columns=["#"] + [f"x{i+1}" for i in range(10)], show="headings", height=15)
    tabla.heading("#", text="#")
    tabla.column("#", width=40)
    for i in range(10):
        tabla.heading(f"x{i+1}", text=f"x{i+1}")
        tabla.column(f"x{i+1}", width=80)
    tabla.pack(side=tk.TOP, padx=10, pady=10)

    fig = plt.Figure(figsize=(6, 3), dpi=100)
    canvas = FigureCanvasTkAgg(fig, master=frame)
    canvas.get_tk_widget().pack()

    resultado_label = tk.Label(frame, text="", font=("Arial", 10), wraplength=900, justify="left")
    resultado_label.pack(pady=5)

    boton = tk.Button(frame, text="Cargar CSV y ejecutar",
                      command=lambda m=metodo, t=tabla, f=fig, c=canvas, r=resultado_label: ejecutar_metodo(t, f, c, m, r))
    boton.pack(pady=5)

root.mainloop()
