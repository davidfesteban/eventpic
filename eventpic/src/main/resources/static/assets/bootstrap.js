/*
  Minimal frontend bootstrap for Eventpic (vanilla JS custom elements).
  Defines <app-shell> and <landing-page> for the initial scaffold.
  More components will be added iteratively.
*/

class LandingPage extends HTMLElement {
  constructor() {
    super();
    this.attachShadow({ mode: 'open' });
    this.render();
  }

  render() {
    this.shadowRoot.innerHTML = `
      <style>
        :host { display: block; font-family: Inter, system-ui, -apple-system, "Segoe UI", Roboto, "Helvetica Neue", Arial; color: var(--fg,#111); }
        .center {
          min-height: calc(100vh - 80px);
          display:flex;
          align-items:center;
          justify-content:center;
        }
        .card {
          text-align:center;
          padding: 48px;
          border-radius: 12px;
          backdrop-filter: blur(4px);
        }
        h1 { font-size: 64px; margin: 0 0 24px; letter-spacing: -2px; }
        .cta {
          margin-top: 20px;
        }
        .btn {
          background: transparent;
          border: 1px solid rgba(0,0,0,0.08);
          padding: 10px 18px;
          border-radius: 8px;
          cursor: pointer;
          font-weight: 600;
        }
        .topbar {
          display:flex;
          gap:16px;
          justify-content: flex-end;
          padding: 20px;
        }
        a { color: inherit; text-decoration: none; }
      </style>

      <div class="center">
        <div class="card">
          <h1>Eventpic</h1>
          <p style="opacity:.7; max-width:560px; margin:0 auto;">
            Share event photos with a simple link or QR. No friction — upload & download with optional passwords and watermarks.
          </p>
          <div class="cta">
            <button class="btn" id="tryBtn">Try for free — no signup</button>
          </div>
        </div>
      </div>
    `;

    this.shadowRoot.getElementById('tryBtn').addEventListener('click', () => {
      // For the scaffold, just navigate to /signup (to be implemented).
      history.pushState(null, '', '/signup');
      window.dispatchEvent(new PopStateEvent('popstate'));
    });
  }
}

class AppShell extends HTMLElement {
  constructor() {
    super();
    this.attachShadow({ mode: 'open' });
    this.render();
    window.addEventListener('popstate', () => this.route());
    this.route();
  }

  render() {
    this.shadowRoot.innerHTML = `
      <style>
        :host { display:block; --bg: #fff; --fg: #111; background: var(--bg); color: var(--fg); min-height:100vh; }
        header { display:flex; align-items:center; justify-content:space-between; padding: 16px 24px; border-bottom: 1px solid rgba(0,0,0,0.04); }
        nav { display:flex; gap:16px; align-items:center; }
        main { padding: 24px; }
        .brand { font-weight:700; font-size:18px; }
        .link { cursor:pointer; color:inherit; text-decoration:none; font-weight:600; }
      </style>
      <header>
        <div class="brand">Eventpic</div>
        <nav>
          <a class="link" href="/pricing" data-link>Pricing</a>
          <a class="link" href="/auth" data-link>Sign up / Log in</a>
        </nav>
      </header>
      <main id="outlet"></main>
    `;
    // delegate clicks for SPA navigation
    this.shadowRoot.querySelectorAll('[data-link]').forEach(a => {
      a.addEventListener('click', (e) => {
        e.preventDefault();
        const href = a.getAttribute('href');
        history.pushState(null, '', href);
        window.dispatchEvent(new PopStateEvent('popstate'));
      });
    });
  }

  route() {
    const path = location.pathname;
    const outlet = this.shadowRoot.getElementById('outlet');
    outlet.innerHTML = '';
    if (path === '/' || path === '') {
      const lp = document.createElement('landing-page');
      outlet.appendChild(lp);
      return;
    }
    // Basic routing placeholders
    if (path.startsWith('/auth') || path.startsWith('/signup') || path.startsWith('/login')) {
      outlet.innerHTML = `<div style="max-width:640px;margin:48px auto;font-size:18px;">
        <h2>Sign up / Log in</h2>
        <p>Google sign-in will be available here in the next iteration.</p>
        <button id="back" class="btn">Back</button>
      </div>`;
      outlet.querySelector('#back').addEventListener('click', () => { history.pushState(null,'','/'); window.dispatchEvent(new PopStateEvent('popstate')); });
      return;
    }

    if (path.startsWith('/pricing')) {
      outlet.innerHTML = `<div style="max-width:720px;margin:48px auto;">
        <h2>Plans</h2>
        <ul>
          <li>Basic - 5GB per event - 2 Events</li>
          <li>Extended-with-Ads - 20GB per event - 5 Events</li>
          <li>Premium - 100GB per event - 5 Events</li>
          <li>Pay-As-You-Go</li>
        </ul>
      </div>`;
      return;
    }

    // Fallback: show landing
    const lp = document.createElement('landing-page');
    outlet.appendChild(lp);
  }
}

customElements.define('landing-page', LandingPage);
customElements.define('app-shell', AppShell);
