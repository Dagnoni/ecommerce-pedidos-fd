// Um campo de formulário: label + input + mensagem de erro.
// Usa as classes globais .campo (index.css). Serve para Cadastro, Pagamento e Login.
export default function Campo({ label, name, erro, ...resto }) {
  return (
    <div className="campo">
      <label htmlFor={name}>{label}</label>
      <input
        id={name}
        name={name}
        className={erro ? "campo--invalido" : ""}
        {...resto}
      />
      {erro && <span className="campo__erro">{erro}</span>}
    </div>
  );
}
