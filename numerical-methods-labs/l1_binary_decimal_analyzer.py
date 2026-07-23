def binario_a_decimal(binario):
    if binario[0] == '1':
        return -((1 << (len(binario) - 1)) - int(binario[1:], 2))
    else:
        return int(binario[1:], 2)

def decimal_a_binario(decimal):
    if decimal < 0:
        return '1' + format((1 << 15) + decimal, '015b')
    else:
        return '0' + format(decimal, '015b')

def imprimir_binario(binario):
    print(f"Signo: {binario[0]}")
    print(f"Mantisa: {binario[1:]}")
    print(f"Valor Decimal: {binario_a_decimal(binario)}")

def imprimir_decimal(decimal):
    binario = decimal_a_binario(decimal)
    print(f"Signo: {binario[0]}")
    print(f"Mantisa: {binario[1:]}")
    print(f"Valor Binario: {binario}")

def main():
    numero = input("Ingrese un número con su respectivo sufijo ('b' o 'd'): ")
    if numero.endswith('b'):
        binario = numero[:-1]
        imprimir_binario(binario)
    elif numero.endswith('d'):
        decimal = int(numero[:-1])
        imprimir_decimal(decimal)
    else:
        print("Formato no reconocido. Asegúrese de usar 'b' para binario y 'd' para decimal.")

if __name__ == "__main__":
    main()