document.addEventListener('DOMContentLoaded', () => {
  const agoraLocal = () => {
    const agora = new Date();
    const deslocamento = agora.getTimezoneOffset() * 60000;
    return new Date(agora.getTime() - deslocamento).toISOString().slice(0, 16);
  };

  document.querySelectorAll('.js-photo-form').forEach((formulario) => {
    const entrada = formulario.querySelector('.js-photo-input');
    const previa = formulario.querySelector('.js-preview');
    const imagem = previa.querySelector('img');
    const salvar = formulario.querySelector('.js-save-photo');
    const abrir = formulario.querySelector('.js-open-camera');
    const dataCaptura = formulario.querySelector('.js-captured-at');
    let urlPrevia;

    abrir.addEventListener('click', () => entrada.click());

    entrada.addEventListener('change', () => {
      const arquivo = entrada.files && entrada.files[0];
      if (!arquivo) return;
      if (urlPrevia) URL.revokeObjectURL(urlPrevia);
      urlPrevia = URL.createObjectURL(arquivo);
      imagem.src = urlPrevia;
      dataCaptura.value = agoraLocal();
      previa.hidden = false;
      salvar.hidden = false;
      abrir.textContent = 'Trocar foto';
    });

    formulario.querySelector('.js-remove-photo').addEventListener('click', () => {
      entrada.value = '';
      imagem.removeAttribute('src');
      dataCaptura.value = '';
      previa.hidden = true;
      salvar.hidden = true;
      abrir.textContent = entrada.id === 'foto-antes' ? '📷 Tirar foto de antes' : '▧ Tirar foto de depois';
      if (urlPrevia) URL.revokeObjectURL(urlPrevia);
      urlPrevia = undefined;
    });

    formulario.addEventListener('submit', () => {
      salvar.disabled = true;
      salvar.textContent = 'Salvando…';
    });
  });
});
