package pt.structquest.ap.api;

import pt.structquest.ap.util.HttpUtil;

/** Página do aluno: mapa de mundos, missão e resposta, com chamadas à API de jogo. */
final class PaginaAluno {

    private PaginaAluno() {}

    static String html(String idAtividade, String idAluno) {
        return TEMPLATE.replace("{{A}}", HttpUtil.esc(idAtividade)).replace("{{S}}", HttpUtil.esc(idAluno));
    }

    private static final String TEMPLATE = """
            <!DOCTYPE html>
            <html lang="pt">
            <head>
            <meta charset="utf-8">
            <meta name="viewport" content="width=device-width, initial-scale=1">
            <title>StructQuest</title>
            <style>
              body { font-family: system-ui, sans-serif; max-width: 720px; margin: 1.5rem auto; padding: 0 1rem; }
              h1 { margin-bottom: .2rem; }
              h2 { margin: 1.2rem 0 .4rem; }
              button.m { display: block; width: 100%; text-align: left; padding: .55rem .7rem; margin: .25rem 0; cursor: pointer; }
              button.m.concluida { background: #e3f4e6; }
              button.m.bloqueada, button.m.esgotada { background: #eee; color: #777; cursor: not-allowed; }
              pre { background: #f4f4f4; padding: .7rem; overflow-x: auto; border-radius: 4px; }
              label.op { display: block; margin: .3rem 0; }
              input[type=text] { width: 100%; padding: .4rem; box-sizing: border-box; }
              #missao { border-top: 1px solid #ccc; margin-top: 1.2rem; }
              .erro { color: #b00020; }
              @media (prefers-color-scheme: dark) {
                body { background: #1e1e1e; color: #eee; }
                button.m { background: #2d2d2d; color: #eee; }
                button.m.concluida { background: #1f3d27; }
                button.m.bloqueada, button.m.esgotada { background: #262626; color: #888; }
                pre { background: #2a2a2a; }
                #missao { border-color: #555; }
              }
            </style>
            </head>
            <body data-a="{{A}}" data-s="{{S}}">
            <h1>StructQuest</h1>
            <p id="xp"></p>
            <div id="mapa"></div>
            <div id="missao"></div>
            <script>
            const B = document.body, A = B.dataset.a, S = B.dataset.s;
            const par = 'activityID=' + encodeURIComponent(A) + '&studentID=' + encodeURIComponent(S);
            const ESTADOS = { concluida: 'concluída', disponivel: 'disponível', bloqueada: 'bloqueada', esgotada: 'tentativas esgotadas' };

            function el(tag, props, ...kids) {
              const e = document.createElement(tag);
              Object.assign(e, props || {});
              kids.forEach(k => e.append(k));
              return e;
            }

            async function api(url, opts) {
              const r = await fetch(url, opts);
              let d = {};
              try { d = await r.json(); } catch (x) {}
              if (!r.ok) throw new Error(d.error || ('Erro ' + r.status));
              return d;
            }

            async function carregarMapa() {
              const m = await api('/api/mapa?' + par);
              document.getElementById('xp').textContent =
                'XP: ' + m.xpTotal + ' · missões concluídas: ' + m.missoesConcluidas + '/' + m.missoesTotal;
              const root = document.getElementById('mapa');
              root.replaceChildren();
              m.mundos.forEach(mu => {
                root.append(el('h2', { textContent: mu.nome }));
                mu.missoes.forEach(ms => {
                  const b = el('button', {
                    textContent: ms.titulo + ' (' + ms.xpBase + ' XP) · ' + ESTADOS[ms.estado],
                    className: 'm ' + ms.estado,
                    disabled: ms.estado !== 'disponivel'
                  });
                  b.onclick = () => abrir(ms.id);
                  root.append(b);
                });
              });
            }

            async function abrir(id) {
              const box = document.getElementById('missao');
              box.replaceChildren();
              try {
                const m = await api('/api/missao/iniciar?missionID=' + encodeURIComponent(id) + '&' + par, { method: 'POST' });
                box.append(el('h2', { textContent: m.titulo }), el('p', { textContent: m.enunciado }));
                if (m.codigo) box.append(el('pre', { textContent: m.codigo }));
                const temOpcoes = m.opcoes && m.opcoes.length > 0;
                const form = el('div');
                if (temOpcoes) {
                  m.opcoes.forEach((o, i) => {
                    const v = String.fromCharCode(97 + i);
                    form.append(el('label', { className: 'op' },
                      el('input', { type: 'radio', name: 'r', value: v }), ' ' + v + ') ' + o));
                  });
                } else {
                  form.append(el('input', { type: 'text', id: 'txt', placeholder: 'A tua resposta' }));
                }
                const msg = el('p');
                const env = el('button', { textContent: 'Submeter' });
                env.onclick = async () => {
                  const sel = temOpcoes ? (form.querySelector('input:checked') || {}).value
                                        : document.getElementById('txt').value;
                  if (!sel) { msg.textContent = 'Escolhe ou escreve uma resposta.'; return; }
                  try {
                    const r = await api('/api/missao/submeter', {
                      method: 'POST',
                      headers: { 'Content-Type': 'application/json' },
                      body: JSON.stringify({ activityID: A, studentID: S, missionID: id, resposta: sel })
                    });
                    msg.textContent = r.feedback + ' (+' + r.xpGanho + ' XP)';
                    if (r.missaoConcluida || r.tentativasRestantes === 0) env.disabled = true;
                    await carregarMapa();
                  } catch (e) { msg.textContent = e.message; }
                };
                box.append(form, env, msg);
              } catch (e) {
                box.append(el('p', { className: 'erro', textContent: e.message }));
              }
            }

            carregarMapa().catch(e => { document.getElementById('mapa').textContent = e.message; });
            </script>
            </body>
            </html>
            """;
}
