/* OPERAÇÃO UNIFICADA — material de estudo para os alunos.
   Este JavaScript controla somente a demonstração visual da modal, das miniaturas
   e da inclusão temporária de uma linha. Nada é enviado ou armazenado. No projeto
   Spring Boot, o controller e os DTOs serão responsáveis por validar e salvar. */
(function () {
  'use strict';

  const dialog = document.getElementById('service-dialog');
  const form = document.getElementById('service-form');
  const title = document.getElementById('service-dialog-title');
  const list = document.getElementById('service-list');
  const message = document.getElementById('operation-message');
  const count = document.getElementById('service-count');
  let editing = false;

  function openDialog(isEditing) {
    editing = isEditing;
    title.textContent = editing ? 'Alterar serviço realizado' : 'Adicionar serviço realizado';
    form.querySelector('[type="submit"]').textContent = editing ? 'Atualizar demonstração' : 'Adicionar à listagem';
    dialog.showModal();
  }

  document.querySelectorAll('[data-open-service]').forEach(function (button) {
    button.addEventListener('click', function () { openDialog(false); });
  });

  document.querySelectorAll('[data-edit-service]').forEach(function (button) {
    button.addEventListener('click', function () { openDialog(true); });
  });

  document.querySelectorAll('[data-close-dialog]').forEach(function (button) {
    button.addEventListener('click', function () { dialog.close(); });
  });

  // Um clique na área escura externa fecha a janela, comportamento esperado em modais.
  dialog.addEventListener('click', function (event) {
    if (event.target === dialog) dialog.close();
  });

  // FileReader cria apenas uma prévia local. Nenhuma imagem sai do dispositivo.
  document.querySelectorAll('[data-gallery]').forEach(function (input) {
    input.addEventListener('change', function () {
      const gallery = document.getElementById(input.dataset.gallery);
      gallery.replaceChildren();
      Array.from(input.files).forEach(function (file, index) {
        const reader = new FileReader();
        reader.addEventListener('load', function () {
          const item = document.createElement('div');
          item.className = 'gallery-thumb';
          const image = document.createElement('img');
          image.src = reader.result;
          image.alt = 'Prévia da foto ' + (index + 1);
          const marker = document.createElement('span');
          marker.className = 'gallery-index';
          marker.textContent = index + 1;
          item.append(image, marker);
          gallery.appendChild(item);
        });
        reader.readAsDataURL(file);
      });
    });
  });

  form.addEventListener('submit', function (event) {
    event.preventDefault();
    if (!form.reportValidity()) return;

    if (!editing) {
      const activity = document.getElementById('atividade').value;
      const location = document.getElementById('local').value;
      const responsible = document.getElementById('responsavel').value;
      const quantity = document.getElementById('quantidade').value;
      const unit = document.getElementById('unidade').value;
      const status = document.getElementById('situacao-servico').value;
      const beforeTotal = document.getElementById('photos-before').files.length;
      const afterTotal = document.getElementById('photos-after').files.length;
      const nextId = 13;

      const row = document.createElement('tr');
      row.innerHTML = '<td>' + nextId + '</td>' +
        '<td><strong></strong><small></small></td>' +
        '<td>11/09/2026<small></small></td>' +
        '<td><span class="photo-count before-count"></span><span class="photo-count after-count"></span></td>' +
        '<td><span class="badge-soft"></span></td>' +
        '<td><button class="btn btn-light" type="button">Alterar</button></td>';
      row.querySelector('td:nth-child(2) strong').textContent = activity;
      row.querySelector('td:nth-child(2) small').textContent = location;
      row.querySelector('td:nth-child(3) small').textContent = responsible + ' · ' + quantity + ' ' + unit;
      row.querySelector('.before-count').textContent = beforeTotal + ' Antes';
      row.querySelector('.after-count').textContent = afterTotal + ' Depois';
      row.querySelector('.badge-soft').textContent = status;
      row.querySelector('button').addEventListener('click', function () { openDialog(true); });
      list.prepend(row);
      count.textContent = '3 registrados';
      message.textContent = 'Serviço incluído somente nesta demonstração. Ao atualizar a página, ele desaparecerá.';
    } else {
      message.textContent = 'Alteração simulada com sucesso. Nenhum dado foi salvo.';
    }

    dialog.close();
  });
})();
