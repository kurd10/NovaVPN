'use strict';

/*
 * NovaVPN Admin - front-end shell.
 * No backend is connected and no records are displayed. Every module renders
 * an honest empty state. Role checks are UI-only and must be enforced by the
 * server; the plans section only reflects undecided product structure.
 */

const state = {
  module: 'overview',
  role: 'superadmin',
  userQuery: '',
  announcementDrafts: []
};

const roles = {
  superadmin: 'Super admin',
  support: 'Support',
  readonly: 'Read-only'
};

const content = document.getElementById('content');
const pageTitle = document.getElementById('page-title');
const toastEl = document.getElementById('toast');

/* Helpers */

function esc(value) {
  return String(value).replace(/[&<>"']/g, (ch) => ({
    '&': '&amp;',
    '<': '&lt;',
    '>': '&gt;',
    '"': '&quot;',
    "'": '&#39;'
  }[ch]));
}

function badge(text, cls) {
  return `<span class="badge ${cls || ''}">${esc(text)}</span>`;
}

function notice(text) {
  return `<p class="banner" role="note"><strong>No backend connected.</strong> ${esc(text)}</p>`;
}

function metricCard(label, note) {
  return `<div class="card"><h3>${esc(label)}</h3><p class="metric">Not available</p><p class="metric-note">${esc(note)}</p></div>`;
}

function kvRow(label, value) {
  return `<div class="kv"><dt>${esc(label)}</dt><dd>${esc(value)}</dd></div>`;
}

function emptyTable(caption, headers, message) {
  return `
    <div class="table-wrap">
      <table>
        <caption>${esc(caption)}</caption>
        <thead><tr>${headers.map((header) => `<th scope="col">${esc(header)}</th>`).join('')}</tr></thead>
        <tbody><tr><td colspan="${headers.length}" class="empty">${esc(message)}</td></tr></tbody>
      </table>
    </div>`;
}

function showToast(message) {
  toastEl.textContent = message;
  toastEl.classList.add('show');
  window.clearTimeout(showToast.timeout);
  showToast.timeout = window.setTimeout(() => toastEl.classList.remove('show'), 3200);
}

function roleLabel() {
  return roles[state.role];
}

/* Modules */

const modules = {
  overview: {
    title: 'Overview',
    render() {
      return `
        ${notice('Metrics require the backend and will appear when it is connected.')}
        <div class="grid">
          ${metricCard('Total users', 'Backend not connected')}
          ${metricCard('Active sessions', 'VPN provider not integrated')}
          ${metricCard('Paid subscriptions', 'Billing not configured')}
          ${metricCard('Open tickets', 'Support backend not connected')}
        </div>
        <section class="section">
          <h2>Service configuration</h2>
          <div class="card">
            <dl style="margin:0">
              ${kvRow('VPN provider', 'Not selected')}
              ${kvRow('Backend', 'Firebase (novavpn-15922)')}
              ${kvRow('Billing', 'Not configured')}
              ${kvRow('Admin authentication', 'Not implemented')}
            </dl>
          </div>
        </section>
        <section class="section">
          <h2>Weekly sessions</h2>
          <div class="card empty">No session data - VPN provider not integrated.</div>
        </section>`;
    }
  },

  users: {
    title: 'Users',
    render() {
      return `
        ${notice('User records can only come from Firebase Authentication plus the Firestore backend.')}
        <div class="toolbar">
          <input id="user-search" class="search" type="search" placeholder="Search users" value="${esc(state.userQuery)}" aria-label="Search users">
          ${badge('Preview role: ' + roleLabel())}
        </div>
        ${emptyTable('Users', ['User', 'Plan', 'Devices', 'Status', 'Last seen', 'Actions'], 'No user records are loaded.')}
        <p class="inline-note">Front-end role preview hides controls only. Real permissions must be enforced by the backend and Firestore rules.</p>`;
    }
  },

  subscriptions: {
    title: 'Subscriptions',
    render() {
      return `
        ${notice('Entitlements are authoritative only in the backend.')}
        ${emptyTable('Subscriptions', ['ID', 'User', 'Plan', 'Source', 'Status', 'Backend verified'], 'No subscription records are loaded.')}
        <p class="inline-note">Google Play Billing and website payment flows are not configured.</p>`;
    }
  },

  servers: {
    title: 'Servers',
    render() {
      return `
        ${notice('No VPN provider is integrated, so there is no live server catalog.')}
        ${emptyTable('Server locations', ['Country', 'City', 'Availability', 'Latency', 'Load'], 'No servers are available.')}
        <p class="inline-note">Latency and load are shown only when measured reliably or supplied by the provider.</p>`;
    }
  },

  plans: {
    title: 'Plans & promotions',
    render() {
      const plans = [
        { name: 'Free', period: 'No billing period' },
        { name: 'Weekly', period: 'Every 7 days' },
        { name: 'Monthly', period: 'Every 30 days' },
        { name: 'Yearly', period: 'Every 365 days' }
      ];
      return `
        ${notice('Prices, benefits and promotional terms are open product decisions.')}
        <div class="plan-grid">
          ${plans.map((plan) => `
            <div class="plan-card">
              <h3>${esc(plan.name)}</h3>
              <p class="hint">${esc(plan.period)}</p>
              <p class="price">Price not set</p>
              <ul>
                <li>${plan.name === 'Free' ? 'No ads (confirmed decision)' : 'Benefits pending decision'}</li>
                <li>Backend entitlement required</li>
              </ul>
              <button type="button" class="btn btn-secondary" data-action="plan-edit" data-plan="${esc(plan.name)}">Edit plan</button>
            </div>`).join('')}
        </div>
        <section class="section">
          <h2>Promotions</h2>
          <div class="card">
            <p style="margin:0">No promotions are configured. Promotional notifications require explicit user consent.</p>
            <button type="button" class="btn btn-secondary" data-action="promo-create" style="margin-top:12px">Create promotion</button>
          </div>
        </section>`;
    }
  },

  announcements: {
    title: 'Announcements',
    render() {
      return `
        ${notice('Drafts stay in this browser session. Nothing is published.')}
        <form id="announcement-form" class="form card">
          <div class="field">
            <label for="ann-title">Title</label>
            <input id="ann-title" name="title" maxlength="120" required>
          </div>
          <div class="field">
            <label for="ann-message">Message</label>
            <textarea id="ann-message" name="message" maxlength="2000" required></textarea>
          </div>
          <div class="field">
            <label for="ann-audience">Audience</label>
            <select id="ann-audience" name="audience">
              <option>All users</option>
              <option>Free plan</option>
              <option>Paid plans</option>
            </select>
          </div>
          <div class="field">
            <label for="ann-when">Schedule</label>
            <input id="ann-when" name="when" type="datetime-local">
          </div>
          <div class="btn-row">
            <button type="submit" class="btn">Save draft</button>
            <button type="button" class="btn btn-secondary" disabled title="Requires the backend and role checks">Publish</button>
          </div>
          <p class="hint">Publishing is disabled until the backend, role checks and audit logging exist.</p>
        </form>
        <section class="section">
          <h2>Drafts in this session</h2>
          ${state.announcementDrafts.length
            ? `<ul class="list-plain">${state.announcementDrafts.map((draft) => `
                <li><strong>${esc(draft.title)}</strong> - ${esc(draft.audience)}<br><span class="hint">${esc(draft.message)}</span></li>`).join('')}</ul>`
            : `<div class="card empty">No drafts yet.</div>`}
        </section>`;
    }
  },

  notifications: {
    title: 'Notifications',
    render() {
      return `
        ${notice('Sending notifications requires Firebase Cloud Messaging and a trusted backend.')}
        <form class="form card" id="notification-form">
          <div class="field">
            <label for="notif-title">Title</label>
            <input id="notif-title" maxlength="120">
          </div>
          <div class="field">
            <label for="notif-message">Message</label>
            <textarea id="notif-message" maxlength="1000"></textarea>
          </div>
          <fieldset class="field" style="border:0;padding:0;margin:0">
            <legend style="font-size:13px;font-weight:600;margin-bottom:6px">Categories</legend>
            <label class="checkbox-row"><input type="checkbox" checked> Subscription updates</label>
            <label class="checkbox-row"><input type="checkbox" checked> Maintenance</label>
            <label class="checkbox-row"><input type="checkbox" checked> Announcements</label>
            <label class="checkbox-row"><input type="checkbox"> Promotions (requires consent)</label>
          </fieldset>
          <div class="btn-row">
            <button type="submit" class="btn" disabled title="Requires backend and FCM">Send</button>
            <span class="hint">Delivery is not configured.</span>
          </div>
        </form>`;
    }
  },

  support: {
    title: 'Support tickets',
    render() {
      return `
        ${notice('Support tickets come from the backend, which is not connected.')}
        ${emptyTable('Tickets', ['Ticket', 'Subject', 'User', 'Status', 'Updated', 'Action'], 'No tickets are loaded.')}
        <section class="section">
          <h2>Reply</h2>
          <div class="card">
            <label for="ticket-reply" class="hint">Reply to a selected ticket</label>
            <textarea id="ticket-reply" style="width:100%;min-height:90px;margin-top:6px" disabled placeholder="Replies are disabled until the support backend exists."></textarea>
            <div class="btn-row" style="margin-top:10px">
              <button type="button" class="btn" disabled title="Requires backend">Send reply</button>
              <span class="hint">Support role: ${esc(roleLabel())} - UI-only preview.</span>
            </div>
          </div>
        </section>`;
    }
  },

  analytics: {
    title: 'Analytics',
    render() {
      return `
        ${notice('Analytics require a privacy-reviewed backend. Aggregate, privacy-conscious data only - never browsing history, DNS queries or traffic destinations.')}
        <div class="grid">
          ${metricCard('Daily active users', 'Analytics not configured')}
          ${metricCard('Connection success', 'VPN provider not integrated')}
          ${metricCard('Avg. session', 'VPN provider not integrated')}
          ${metricCard('Crash-free users', 'Crashlytics not configured')}
        </div>
        <section class="section">
          <h2>Sessions this week</h2>
          <div class="card empty">No analytics data.</div>
        </section>`;
    }
  },

  settings: {
    title: 'Settings',
    render() {
      return `
        ${notice('Configuration is read-only. No setting on this page changes the service.')}
        <div class="card">
          <dl style="margin:0">
            ${kvRow('VPN provider', 'Not selected')}
            ${kvRow('OpenVPN engine', 'Not integrated')}
            ${kvRow('Backend', 'Firebase (novavpn-15922)')}
            ${kvRow('Billing', 'Not configured')}
            ${kvRow('Admin authentication', 'Not implemented')}
            ${kvRow('Audit logging', 'Backend required')}
            ${kvRow('Push notifications', 'Not configured')}
          </dl>
        </div>
        <section class="section">
          <h2>Feature flags (preview)</h2>
          <div class="card">
            <label class="checkbox-row"><input type="checkbox" disabled> Real VPN connections</label>
            <label class="checkbox-row"><input type="checkbox" disabled> Billing</label>
            <label class="checkbox-row"><input type="checkbox" disabled> Website payments</label>
            <label class="checkbox-row"><input type="checkbox" disabled> Promotional notifications</label>
            <p class="hint">Flags are disabled until their dependencies exist and are approved.</p>
          </div>
        </section>`;
    }
  },

  audit: {
    title: 'Audit logs',
    render() {
      return `
        ${notice('Audit records are written by the backend, which is not connected.')}
        ${emptyTable('Audit trail', ['Time', 'Actor', 'Action', 'Target'], 'No audit records are loaded.')}`;
    }
  }
};

/* Rendering */

function render() {
  pageTitle.textContent = modules[state.module].title;
  content.innerHTML = modules[state.module].render();
}

/* Events */

document.querySelectorAll('[data-module]').forEach((button) => {
  button.addEventListener('click', () => {
    state.module = button.dataset.module;
    document.querySelectorAll('[data-module]').forEach((item) => {
      if (item === button) item.setAttribute('aria-current', 'page');
      else item.removeAttribute('aria-current');
    });
    render();
  });
});

document.getElementById('role-select').addEventListener('change', (event) => {
  state.role = event.target.value;
  render();
  showToast(`Preview role changed to ${roleLabel()} (UI only).`);
});

content.addEventListener('input', (event) => {
  if (event.target.id === 'user-search') {
    state.userQuery = event.target.value;
    render();
    const search = document.getElementById('user-search');
    search.focus();
    search.setSelectionRange(search.value.length, search.value.length);
  }
});

content.addEventListener('click', (event) => {
  const button = event.target.closest('[data-action]');
  if (!button || button.disabled) return;
  const action = button.dataset.action;

  if (action === 'plan-edit') {
    showToast(`No backend: plan "${button.dataset.plan}" was not modified.`);
  } else if (action === 'promo-create') {
    showToast('No backend: promotions require consent handling and audit logging.');
  }
});

content.addEventListener('submit', (event) => {
  if (event.target.id === 'notification-form') {
    event.preventDefault();
    showToast('No backend: notifications were not sent.');
    return;
  }
  if (event.target.id !== 'announcement-form') return;
  event.preventDefault();
  const form = new FormData(event.target);
  const title = String(form.get('title') || '').trim();
  const message = String(form.get('message') || '').trim();
  if (!title || !message) {
    showToast('Title and message are required.');
    return;
  }
  state.announcementDrafts.unshift({
    title,
    message,
    audience: String(form.get('audience') || 'All users'),
    when: String(form.get('when') || '')
  });
  render();
  showToast('Draft saved in this browser session only. Nothing was published.');
});

render();
