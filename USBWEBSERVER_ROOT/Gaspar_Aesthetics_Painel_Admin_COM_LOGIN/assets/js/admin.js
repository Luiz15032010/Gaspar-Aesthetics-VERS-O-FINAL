async function envia(dados) {
    const fd = new FormData();
    for (const k in dados) {
        fd.append(k, dados[k]);
    }
    try {
        const resp = await fetch('api_admin.php', {
            method: 'POST',
            body: fd
        });
        return await resp.json();
    } catch (erro) {
        console.error("Erro na requisição:", erro);
        return {
            ok: false
        };
    }
}

function abrirAba(id, item) {
    document.querySelectorAll('.painel').forEach(p => p.style.display = 'none');
    document.querySelectorAll('.item').forEach(i => i.classList.remove('ativo'));
    document.getElementById(id).style.display = 'block';
    item.classList.add('ativo');
}

async function cadastrarCliente(e) {
    e.preventDefault();
    const f = e.target;
    const res = await envia({
        acao: 'cadCliente',
        nome: f.nome.value,
        cpf: f.cpf.value,
        email: f.email.value,
        nasc: f.nasc.value
    });
    if (res.ok) { location.href = '?aba=clientes'; } else { alert(res.erro || 'Não foi possível cadastrar o cliente.'); }
}

async function excluirCliente(id) {
    if (!confirm('Tem certeza que deseja excluir este cliente?')) return;
    const res = await envia({
        acao: 'exCliente',
        id: id
    });
    if (res.ok) { location.href = '?aba=clientes'; } else { alert(res.erro || 'Não foi possível excluir o cliente.'); }
}

async function cadastrarProduto(e) {
    e.preventDefault();
    const f = e.target;
    const res = await envia({
        acao: 'cadProduto',
        nome: f.nome.value,
        idMarca: f.idMarca.value,
        idCategoria: f.idCategoria.value,
        preco: f.preco.value,
        estoque: f.estoque.value,
        desc: f.desc.value
    });
    if (res.ok) {
        alert('Produto cadastrado com sucesso! Ele já está disponível para registrar uma venda.');
        const destino = f.getAttribute('data-redirect') || 'produtos';
        location.href = '?aba=' + destino;
    } else {
        alert(res.erro || 'Não foi possível cadastrar o produto.');
    }
}

async function registrarVenda(e) {
    e.preventDefault();
    const f = e.target;
    const res = await envia({
        acao: 'registrarVenda',
        idProduto: f.idProduto.value,
        quantidade: f.quantidade.value,
        idCliente: f.idCliente.value,
        idVendedor: f.idVendedor.value,
        formaDePagamento: f.formaDePagamento.value
    });

    if (res.ok) {
        alert('Venda registrada com sucesso! O estoque foi atualizado.');
        location.href = '?aba=compras';
    } else {
        alert(res.erro || 'Não foi possível registrar a venda.');
    }
}

async function excluirProduto(id) {
    if (!confirm('Tem certeza que deseja excluir este produto?')) return;
    const res = await envia({
        acao: 'exProduto',
        id: id
    });
    if (res.ok) { location.href = '?aba=produtos'; } else { alert(res.erro || 'Não foi possível excluir o produto.'); }
}

async function mudarEstoque(id, delta) {
    let el = document.getElementById('est-' + id);
    let v = parseInt(el.textContent) + delta;
    if (v < 0) v = 0;

    el.textContent = v;
    document.getElementById('un-' + id).textContent = v + ' un.';

    let st = document.getElementById('st-' + id);
    if (v === 0) {
        st.textContent = 'Sem estoque';
        st.className = 'badge vermelho';
    } else if (v <= 5) {
        st.textContent = 'Baixo';
        st.className = 'badge amarelo';
    } else {
        st.textContent = 'Disponível';
        st.className = 'badge verde';
    }

    const res = await envia({
        acao: 'setEstoque',
        id: id,
        v: v
    });
    if (!res.ok) { alert(res.erro || 'Não foi possível atualizar o estoque.'); location.reload(); }
}

async function cadastrarMarca(e) {
    e.preventDefault();
    const f = e.target;
    const res = await envia({
        acao: 'cadMarca',
        nome: f.nome.value
    });
    if (res.ok) { location.href = '?aba=marcas'; } else { alert(res.erro || 'Não foi possível cadastrar a marca.'); }
}

async function excluirMarca(id) {
    if (!confirm('Excluir esta marca? Os produtos ligados a ela ficarão sem marca.')) return;
    const res = await envia({
        acao: 'exMarca',
        id: id
    });
    if (res.ok) { location.href = '?aba=marcas'; } else { alert(res.erro || 'Não foi possível excluir a marca.'); }
}

async function cadastrarCategoria(e) {
    e.preventDefault();
    const f = e.target;
    const res = await envia({
        acao: 'cadCategoria',
        nome: f.nome.value
    });
    if (res.ok) { location.href = '?aba=categorias'; } else { alert(res.erro || 'Não foi possível cadastrar a categoria.'); }
}

async function excluirCategoria(id) {
    if (!confirm('Excluir esta categoria? Os produtos ligados a ela ficarão sem categoria.')) return;
    const res = await envia({
        acao: 'exCategoria',
        id: id
    });
    if (res.ok) { location.href = '?aba=categorias'; } else { alert(res.erro || 'Não foi possível excluir a categoria.'); }
}

async function cadastrarVendedor(e) {
    e.preventDefault();
    const f = e.target;
    const res = await envia({
        acao: 'cadVendedor',
        nome: f.nome.value,
        usuario: f.usuario.value,
        senha: f.senha.value
    });
    if (res.ok) { location.href = '?aba=vendedores'; } else { alert(res.erro || 'Não foi possível cadastrar o vendedor.'); }
}

async function excluirVendedor(id) {
    if (!confirm('Tem certeza que deseja excluir este vendedor?')) return;
    const res = await envia({
        acao: 'exVendedor',
        id: id
    });
    if (res.ok) { location.href = '?aba=vendedores'; } else { alert(res.erro || 'Não foi possível excluir o vendedor.'); }
}