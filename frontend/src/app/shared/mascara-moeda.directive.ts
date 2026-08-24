import { Directive, ElementRef, HostListener, Renderer2, forwardRef, inject } from '@angular/core';
import { ControlValueAccessor, NG_VALUE_ACCESSOR } from '@angular/forms';

/**
 * Máscara de moeda (R$) pra inputs de valor monetário: formata "R$ 0,00"
 * conforme o usuário digita, mas o FormControl continua guardando um
 * number puro (ex: 381.4), sem precisar de conversão manual no submit.
 *
 * Uso: <input type="text" inputmode="decimal" formControlName="valor" appMascaraMoeda />
 */
@Directive({
  selector: 'input[appMascaraMoeda]',
  standalone: true,
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: forwardRef(() => MascaraMoedaDirective),
      multi: true,
    },
  ],
})
export class MascaraMoedaDirective implements ControlValueAccessor {
  private readonly el = inject(ElementRef<HTMLInputElement>);
  private readonly renderer = inject(Renderer2);

  private onChange: (valor: number) => void = () => {};
  private onTouched: () => void = () => {};

  constructor() {
    this.renderer.setAttribute(this.el.nativeElement, 'inputmode', 'decimal');
  }

  @HostListener('input', ['$event'])
  aoDigitar(event: Event): void {
    const valorDigitado = (event.target as HTMLInputElement).value;
    const digitos = valorDigitado.replace(/\D/g, '');
    const numero = digitos ? Number(digitos) / 100 : 0;
    this.renderer.setProperty(this.el.nativeElement, 'value', this.formatar(numero));
    this.onChange(numero);
  }

  @HostListener('blur')
  aoSair(): void {
    this.onTouched();
  }

  writeValue(valor: number | null): void {
    this.renderer.setProperty(this.el.nativeElement, 'value', this.formatar(valor ?? 0));
  }

  registerOnChange(fn: (valor: number) => void): void {
    this.onChange = fn;
  }

  registerOnTouched(fn: () => void): void {
    this.onTouched = fn;
  }

  setDisabledState(estaDesabilitado: boolean): void {
    this.renderer.setProperty(this.el.nativeElement, 'disabled', estaDesabilitado);
  }

  private formatar(numero: number): string {
    return numero.toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
  }
}
