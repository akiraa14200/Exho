import { useState } from "react";

type NavItem = "Home" | "Explore" | "Search" | "Library";

const navItems: { label: NavItem; icon: string }[] = [
  { label: "Home", icon: "⌂" },
  { label: "Explore", icon: "◈" },
  { label: "Search", icon: "⌕" },
  { label: "Library", icon: "▤" },
];

function BrandMark() {
  return <span className="brand-mark" aria-hidden="true">e</span>;
}

function IconButton({ label, children }: { label: string; children: React.ReactNode }) {
  return <button className="icon-button" type="button" aria-label={label}>{children}</button>;
}

function Artwork({ tone = "one", className = "" }: { tone?: string; className?: string }) {
  return <div className={`artwork artwork--${tone} ${className}`} aria-hidden="true"><span /></div>;
}

function App() {
  const [activeNav, setActiveNav] = useState<NavItem>("Home");

  return (
    <div className="app-frame">
      <aside className="sidebar">
        <a className="brand" href="#" aria-label="EXHO home">
          <BrandMark />
          <span>EXHO</span>
        </a>
        <p className="nav-caption">MENU</p>
        <nav className="side-nav" aria-label="Main navigation">
          {navItems.map((item) => (
            <button
              className={`nav-link ${activeNav === item.label ? "is-active" : ""}`}
              key={item.label}
              onClick={() => setActiveNav(item.label)}
              type="button"
            >
              <span className="nav-icon" aria-hidden="true">{item.icon}</span>
              {item.label}
            </button>
          ))}
        </nav>
        <div className="sidebar-bottom">
          <div className="sidebar-note">
            <span className="status-dot" />
            <span>YOUR SOUND. YOUR SPACE.</span>
          </div>
          <span className="sidebar-version">EXHO · V1</span>
        </div>
      </aside>

      <main className="main-panel">
        <header className="topbar">
          <div className="mobile-brand"><BrandMark /><strong>EXHO</strong></div>
          <div className="topbar-greeting">
            <span className="eyebrow">YOUR PERSONAL SOUNDSPACE</span>
            <h1>{activeNav === "Home" ? "Good music, good mood." : activeNav}</h1>
          </div>
          <div className="topbar-actions">
            <button className="search-trigger" type="button" onClick={() => setActiveNav("Search")}>
              <span aria-hidden="true">⌕</span><span>Search your sound</span><kbd>⌘ K</kbd>
            </button>
            <IconButton label="Notifications">♧</IconButton>
            <button className="avatar-button" type="button" aria-label="Profile">R</button>
          </div>
        </header>

        <div className="content-scroll">
          <section className="hero-section">
            <div className="hero-copy">
              <span className="pill-label"><span className="status-dot" /> THE SOUND OF NOW</span>
              <h2>Find your<br /><em>frequency.</em></h2>
              <p>A space for the songs that feel like you.</p>
              <button className="primary-button" type="button" onClick={() => setActiveNav("Explore")}>
                Explore music <span aria-hidden="true">↗</span>
              </button>
            </div>
            <div className="hero-art" aria-hidden="true">
              <div className="hero-orbit hero-orbit--one" />
              <div className="hero-orbit hero-orbit--two" />
              <div className="hero-disc"><span>EXHO</span></div>
              <span className="hero-star hero-star--one">✳</span>
              <span className="hero-star hero-star--two">✦</span>
              <span className="hero-coordinate">SOUND / 001</span>
            </div>
            <div className="hero-index">01 <span /> 04</div>
          </section>

          <section className="section-block">
            <div className="section-heading">
              <div><span className="eyebrow">A LITTLE BIT OF EVERYTHING</span><h2>Quick picks</h2></div>
              <button className="text-link" type="button" onClick={() => setActiveNav("Explore")}>See all <span>↗</span></button>
            </div>
            <div className="quick-grid">
              {["Late night drive", "Soft focus", "New energy", "Slow mornings"].map((name, index) => (
                <button className="quick-card" key={name} type="button">
                  <Artwork tone={["one", "two", "three", "four"][index]} />
                  <span>{name}</span><span className="quick-arrow">↗</span>
                </button>
              ))}
            </div>
          </section>

          <section className="section-block trending-block">
            <div className="section-heading">
              <div><span className="eyebrow">WHAT'S MOVING</span><h2>Trending now</h2></div>
              <span className="coming-label">DISCOVERY COMING NEXT</span>
            </div>
            <div className="empty-state">
              <span className="empty-symbol">✳</span>
              <div><strong>Your next favourite is out there.</strong><p>Music discovery and live catalogue results arrive in the next build step.</p></div>
            </div>
          </section>
        </div>
      </main>

      <nav className="mobile-nav" aria-label="Mobile navigation">
        {navItems.map((item) => (
          <button className={activeNav === item.label ? "is-active" : ""} key={item.label} onClick={() => setActiveNav(item.label)} type="button">
            <span aria-hidden="true">{item.icon}</span><small>{item.label}</small>
          </button>
        ))}
      </nav>

      <footer className="mini-player" aria-label="Music player">
        <div className="mini-track">
          <Artwork tone="placeholder" className="mini-art" />
          <div><strong>Nothing playing yet</strong><span>Choose a track to get started</span></div>
        </div>
        <div className="mini-controls">
          <button type="button" aria-label="Previous track" disabled>◀</button>
          <button className="play-button" type="button" aria-label="Play" disabled>▶</button>
          <button type="button" aria-label="Next track" disabled>▶</button>
        </div>
        <div className="mini-progress"><span /></div>
        <div className="mini-extra"><span>--:--</span><span>◖))</span></div>
      </footer>
    </div>
  );
}

export default App;
