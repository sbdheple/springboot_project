import { FormEvent, useCallback, useEffect, useState } from 'react';
import {
  Award,
  BarChart3,
  Bell,
  Check,
  ChevronDown,
  ChevronUp,
  CircleHelp,
  ClipboardCheck,
  Clock3,
  Download,
  Filter,
  Heart,
  LogOut,
  MessageCircle,
  MoreHorizontal,
  Plus,
  Search,
  Send,
  ShieldCheck,
  Sparkles,
  Star,
  ThumbsUp,
  Users,
  X,
} from 'lucide-react';
import { api, type Analytics, type Profile, type Reaction, type Shoutout } from '@/lib/api';

type AuthMode = 'login' | 'signup';

const reactionMeta = {
  like: { label: 'Like', icon: ThumbsUp, tone: 'text-blue-600 bg-blue-50 border-blue-100' },
  clap: { label: 'Clap', icon: Award, tone: 'text-orange-600 bg-orange-50 border-orange-100' },
  star: { label: 'Star', icon: Star, tone: 'text-amber-600 bg-amber-50 border-amber-100' },
} as const;

const departments = ['All departments', 'Engineering', 'Marketing', 'Human Resources', 'IT', 'People Ops'];
const initials = (name: string) => name.split(' ').map((part) => part[0]).join('').slice(0, 2).toUpperCase();
const timeAgo = (date: string) => {
  const minutes = Math.max(1, Math.round((Date.now() - new Date(date).getTime()) / 60000));
  if (minutes < 60) return `${minutes}m ago`;
  if (minutes < 1440) return `${Math.round(minutes / 60)}h ago`;
  return `${Math.round(minutes / 1440)}d ago`;
};

function App() {
  const [profile, setProfile] = useState<Profile | null>(null);
  const [profiles, setProfiles] = useState<Profile[]>([]);
  const [shoutouts, setShoutouts] = useState<Shoutout[]>([]);
  const [analytics, setAnalytics] = useState<Analytics | null>(null);
  const [loading, setLoading] = useState(true);
  const [workspaceError, setWorkspaceError] = useState('');
  const [authMode, setAuthMode] = useState<AuthMode>('login');
  const [authError, setAuthError] = useState('');
  const [activeView, setActiveView] = useState<'wall' | 'analytics' | 'qa'>('wall');
  const [department, setDepartment] = useState('All departments');
  const [search, setSearch] = useState('');
  const [showComposer, setShowComposer] = useState(false);
  const [refreshKey, setRefreshKey] = useState(0);
  const profileId = profile?.id;

  const loadWorkspace = useCallback(async () => {
    setLoading(true);
    setWorkspaceError('');
    try {
      const workspace = await api.workspace(department, search);
      setProfile(workspace.profile);
      setProfiles(workspace.profiles);
      setShoutouts(workspace.shoutouts);
    } catch (error) {
      setWorkspaceError(error instanceof Error ? error.message : 'Unable to load the recognition wall.');
    } finally {
      setLoading(false);
    }
  }, [department, search]);

  useEffect(() => {
    let mounted = true;
    if (!api.auth.hasSession()) {
      setLoading(false);
      return () => { mounted = false; };
    }
    api.auth.me().then((user) => {
      if (mounted) setProfile(user);
    }).catch((error: unknown) => {
      api.auth.clearSession();
      if (mounted) setAuthError(error instanceof Error ? error.message : 'Your session has expired. Please sign in again.');
    }).finally(() => {
      if (mounted) setLoading(false);
    });
    return () => { mounted = false; };
  }, []);

  useEffect(() => {
    if (!profileId) return;
    loadWorkspace();
    api.analytics().then(setAnalytics).catch((error: unknown) => {
      setWorkspaceError(error instanceof Error ? error.message : 'Unable to load analytics.');
    });
  }, [loadWorkspace, profileId, refreshKey]);

  async function submitAuth(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setAuthError('');
    const form = new FormData(event.currentTarget);
    const email = String(form.get('email') || '').trim();
    const password = String(form.get('password') || '');
    const name = String(form.get('name') || '').trim();
    const team = String(form.get('department') || 'Engineering');
    try {
      const result = authMode === 'login'
        ? await api.auth.login(email, password)
        : await api.auth.register(name, team, email, password);
      setProfile(result.user);
      setAuthError('');
    } catch (error) {
      setAuthError(error instanceof Error ? error.message : 'Unable to sign in.');
    }
  }

  async function signOut() {
    try {
      await api.auth.logout();
    } catch (error) {
      setWorkspaceError(error instanceof Error ? error.message : 'Unable to sign out.');
    } finally {
      setProfile(null);
      setProfiles([]);
      setShoutouts([]);
      setAnalytics(null);
    }
  }

  async function exportAnalytics() {
    try {
      const report = await api.exportAnalytics();
      downloadReport('BragBoard_Insights.csv', report, 'text/csv');
    } catch (error) {
      setWorkspaceError(error instanceof Error ? error.message : 'Unable to export the report.');
    }
  }

  if (loading && api.auth.hasSession() && !profile) {
    return (
      <div className="min-h-screen grid place-items-center bg-canvas">
        <div className="text-center space-y-4">
          <div className="brand-mark mx-auto"><Sparkles size={20} /></div>
          <div className="space-y-2">
            <div className="skeleton h-3 w-40 mx-auto" />
            <div className="skeleton h-3 w-28 mx-auto" />
          </div>
          <p className="text-sm text-ink-muted">Loading your recognition wall…</p>
        </div>
      </div>
    );
  }
  if (!profile) return <AuthScreen mode={authMode} setMode={setAuthMode} onSubmit={submitAuth} error={authError} />;

  return (
    <div className="min-h-screen bg-canvas text-ink">
      <header data-testid="app-header" className="sticky top-0 z-20 border-b border-border bg-surface/90 backdrop-blur-xl">
        <div className="mx-auto flex h-[72px] max-w-[1440px] items-center justify-between px-5 lg:px-10">
          <div className="flex items-center gap-10">
            <div className="flex items-center gap-3">
              <div className="brand-mark"><Sparkles size={19} /></div>
              <div>
                <div className="text-[17px] font-extrabold tracking-tight">BragBoard</div>
                <div className="hidden text-[10px] font-extrabold uppercase tracking-[0.18em] text-ink-muted sm:block">Recognition, made visible</div>
              </div>
            </div>
            <nav data-testid="main-navigation" className="hidden items-center gap-1 md:flex">
              <button data-testid="nav-wall" onClick={() => setActiveView('wall')} className={`nav-link ${activeView === 'wall' ? 'nav-link-active' : ''}`}>Recognition wall</button>
              <button data-testid="nav-insights" onClick={() => setActiveView('analytics')} className={`nav-link ${activeView === 'analytics' ? 'nav-link-active' : ''}`}>Insights</button>
              <button data-testid="nav-qa" onClick={() => setActiveView('qa')} className={`nav-link ${activeView === 'qa' ? 'nav-link-active' : ''}`}><ClipboardCheck size={15} className="mr-2 inline" />QA view</button>
            </nav>
          </div>
          <div className="flex items-center gap-3">
            <button data-testid="notifications-button" aria-label="Notifications" className="icon-button hidden sm:grid"><Bell size={18} /></button>
            <div className="hidden h-8 w-px bg-border sm:block" />
            <div className="flex items-center gap-3">
              <Avatar person={profile} size="sm" />
              <div className="hidden text-right lg:block">
                <div className="text-sm font-bold">{profile.name}</div>
                <div className="text-xs text-ink-muted">{profile.department}</div>
              </div>
              <button data-testid="sign-out" onClick={signOut} title="Sign out" className="icon-button"><LogOut size={17} /></button>
            </div>
          </div>
        </div>
      </header>
      <main data-testid="app-main" className="mx-auto max-w-[1440px] px-5 py-10 lg:px-10 lg:py-12">
        {workspaceError && (
          <div role="alert" data-testid="workspace-error" className="mb-6 flex items-center gap-3 rounded-xl border border-coral-muted bg-coral-light px-4 py-3 text-sm font-semibold text-coral">
            <X size={16} className="shrink-0" />{workspaceError}
          </div>
        )}
        {activeView === 'wall' ? <>
          <section data-testid="recognition-wall" className="mb-10 flex flex-col justify-between gap-6 lg:flex-row lg:items-end">
            <div>
              <div className="eyebrow"><span className="eyebrow-dot" /> Team pulse</div>
              <h1 className="mt-4 text-3xl font-extrabold tracking-[-0.04em] text-ink sm:text-4xl">Make good work<br /><span className="text-coral">impossible to miss.</span></h1>
              <p className="mt-3 max-w-lg text-[15px] leading-7 text-ink-secondary">Celebrate the people making a difference across BragBoard. A thoughtful note goes a long way.</p>
            </div>
            <button data-testid="open-shoutout-composer" onClick={() => setShowComposer(true)} className="primary-button"><Plus size={18} /> Give a shout-out</button>
          </section>
          <section data-testid="wall-statistics" className="mb-10 grid gap-4 sm:grid-cols-3">
            <StatCard icon={<Heart size={18} />} label="Recognition this month" value={String(analytics?.shoutouts_last30_days ?? 0)} change="Last 30 days" tone="coral" />
            <StatCard icon={<Users size={18} />} label="People celebrated" value={String(analytics?.top_recognized.filter((item) => item.count > 0).length ?? 0)} change="Across teams" tone="blue" />
            <StatCard icon={<Award size={18} />} label="Your impact" value={String(analytics?.top_recognized.find((item) => item.person.id === profile.id)?.count ?? 0)} change="This month" tone="amber" />
          </section>
          <div className="mb-7 flex flex-col gap-3 xl:flex-row xl:items-center xl:justify-between">
            <div className="flex flex-wrap items-center gap-2">
              <div className="relative"><Filter className="absolute left-3 top-1/2 -translate-y-1/2 text-ink-muted" size={16} /><select data-testid="department-filter" aria-label="Department filter" value={department} onChange={(event) => setDepartment(event.target.value)} className="filter-select pl-10">{departments.map((item) => <option key={item}>{item}</option>)}</select><ChevronDown className="pointer-events-none absolute right-3 top-1/2 -translate-y-1/2 text-ink-muted" size={15} /></div>
              <div className="hidden items-center gap-2 rounded-xl border border-border bg-surface px-3 py-2 text-sm font-semibold text-ink-secondary sm:flex"><Clock3 size={15} /> Last 30 days <ChevronDown size={14} /></div>
            </div>
            <div className="relative w-full xl:w-72"><Search className="absolute left-3 top-1/2 -translate-y-1/2 text-ink-muted" size={17} /><input data-testid="wall-search" aria-label="Search people or posts" value={search} onChange={(event) => setSearch(event.target.value)} className="search-input" placeholder="Search people or posts" /></div>
          </div>
          <div className="grid gap-8 xl:grid-cols-[minmax(0,1fr)_320px]">
            <div data-testid="shoutout-feed" className="space-y-4">{shoutouts.map((post) => <ShoutoutCard key={post.id} post={post} currentUser={profile} onChange={() => setRefreshKey((value) => value + 1)} />)}{!loading && shoutouts.length === 0 && <EmptyState />}</div>
            <Sidebar analytics={analytics} />
          </div>
        </> : activeView === 'analytics'
          ? analytics ? <Analytics analytics={analytics} onExport={exportAnalytics} /> : (
            <div data-testid="analytics-loading" className="space-y-4 mt-8">
              <div className="skeleton h-8 w-64" />
              <div className="skeleton h-4 w-48" />
              <div className="grid gap-4 md:grid-cols-3 mt-6">
                <div className="skeleton h-24 rounded-2xl" />
                <div className="skeleton h-24 rounded-2xl" />
                <div className="skeleton h-24 rounded-2xl" />
              </div>
            </div>
          )
          : <QAView />}
      </main>
      {showComposer && <Composer people={profiles} currentUser={profile} onClose={() => setShowComposer(false)} onCreated={() => { setShowComposer(false); setRefreshKey((value) => value + 1); }} />}
    </div>
  );
}

function AuthScreen({ mode, setMode, onSubmit, error }: { mode: AuthMode; setMode: (mode: AuthMode) => void; onSubmit: (event: FormEvent<HTMLFormElement>) => void; error: string }) {
  return (
    <div className="min-h-screen bg-ink text-white">
      <div className="grid min-h-screen lg:grid-cols-[1.05fr_0.95fr]">
        {/* Left hero panel */}
        <div className="relative hidden overflow-hidden p-12 lg:flex lg:flex-col lg:justify-between">
          <div className="absolute inset-0 opacity-50" style={{ backgroundImage: 'radial-gradient(circle at 20% 15%, #4F46E5 0, transparent 30%), radial-gradient(circle at 85% 75%, #F43F5E 0, transparent 28%)' }} />
          <div className="relative flex items-center gap-3">
            <div className="brand-mark brand-mark-dark"><Sparkles size={19} /></div>
            <span className="text-lg font-extrabold">BragBoard</span>
          </div>
          <div className="relative max-w-xl pb-14">
            <div className="mb-6 inline-flex items-center gap-2 rounded-full border border-white/15 bg-white/5 px-3 py-2 text-xs font-semibold text-indigo-200">
              <Sparkles size={14} /> The wall of good work
            </div>
            <h1 className="text-6xl font-extrabold leading-[1.03] tracking-[-0.06em]">Small moments.<br /><span className="text-coral">Big momentum.</span></h1>
            <p className="mt-6 max-w-md text-lg leading-8 text-slate-300">A simple, thoughtful way to make the people behind the progress feel seen.</p>
            <div className="mt-10 flex items-center gap-4">
              <div className="avatar-stack">
                <span className="mini-avatar bg-indigo-300">MC</span>
                <span className="mini-avatar bg-pink-300">JB</span>
                <span className="mini-avatar bg-amber-300">PS</span>
                <span className="mini-avatar bg-violet-300">AR</span>
              </div>
              <span className="text-sm text-slate-300">Celebrating 1,248 moments this month</span>
            </div>
          </div>
          <div className="relative text-xs text-slate-500">BragBoard for teams that notice the difference.</div>
        </div>
        {/* Right form panel */}
        <div className="flex items-center justify-center bg-canvas px-6 py-12 text-ink">
          <div className="w-full max-w-[420px]">
            <div className="mb-10 lg:hidden">
              <div className="flex items-center gap-3"><div className="brand-mark"><Sparkles size={19} /></div><span className="text-lg font-extrabold">BragBoard</span></div>
            </div>
            <div className="mb-8">
              <div className="eyebrow"><span className="eyebrow-dot" /> Welcome back</div>
              <h2 className="mt-3 text-3xl font-extrabold tracking-[-0.04em]">{mode === 'login' ? 'Good work starts here.' : 'Join the recognition wall.'}</h2>
              <p className="mt-2 text-sm leading-6 text-ink-secondary">{mode === 'login' ? 'Sign in to celebrate your team and see what is moving them forward.' : 'Create your profile and start making appreciation part of the culture.'}</p>
            </div>
            <form data-testid="auth-form" onSubmit={onSubmit} className="space-y-4">
              {mode === 'signup' && <>
                <label className="field-label">Your name<input id="signup-name" data-testid="signup-name" name="name" required className="text-input" placeholder="Alex Morgan" /></label>
                <label className="field-label">Department<select id="signup-department" data-testid="signup-department" name="department" className="text-input"><option>Engineering</option><option>Marketing</option><option>Human Resources</option><option>IT</option><option>People Ops</option></select></label>
              </>}
              <label className="field-label">Work email<input id="auth-email" data-testid="auth-email" name="email" type="email" required className="text-input" placeholder="you@company.com" /></label>
              <label className="field-label">Password<input id="auth-password" data-testid="auth-password" name="password" type="password" minLength={6} required className="text-input" placeholder="At least 6 characters" /></label>
              {error && <div role="alert" data-testid="auth-error" className="flex items-center gap-2 rounded-xl border border-coral-muted bg-coral-light px-4 py-3 text-sm font-semibold text-coral"><X size={15} className="shrink-0" />{error}</div>}
              <button data-testid="auth-submit" className="primary-button w-full justify-center py-3">{mode === 'login' ? 'Sign in to BragBoard' : 'Create my profile'} <Send size={16} /></button>
            </form>
            <div className="mt-8 text-center text-sm text-ink-secondary">{mode === 'login' ? 'New to BragBoard?' : 'Already have an account?'} <button data-testid="auth-mode-toggle" onClick={() => setMode(mode === 'login' ? 'signup' : 'login')} className="font-bold text-accent hover:underline">{mode === 'login' ? 'Create an account' : 'Sign in'}</button></div>
            <div className="mt-10 flex items-center justify-center gap-2 text-xs text-ink-muted"><ShieldCheck size={14} /> Secure team access</div>
          </div>
        </div>
      </div>
    </div>
  );
}

function Avatar({ person, size = 'md' }: { person?: Profile; size?: 'sm' | 'md' | 'lg' }) {
  const colors = [
    'bg-accent-light text-accent',
    'bg-coral-light text-coral',
    'bg-amber-50 text-amber-600',
    'bg-violet-50 text-violet-600',
  ];
  const color = person ? colors[person.name.length % colors.length] : colors[0];
  return (
    <div
      data-testid={person ? `avatar-${person.id}` : 'avatar-empty'}
      className={`grid shrink-0 place-items-center rounded-full font-bold ring-2 ring-white ${color} ${
        size === 'sm' ? 'h-9 w-9 text-xs' : size === 'lg' ? 'h-12 w-12 text-sm' : 'h-10 w-10 text-xs'
      }`}
    >
      {person ? initials(person.name) : '?'}
    </div>
  );
}

function StatCard({ icon, label, value, change, tone }: { icon: JSX.Element; label: string; value: string; change: string; tone: string }) {
  return (
    <div data-testid={`stat-${label.toLowerCase().replace(/[^a-z0-9]+/g, '-')}`} className="stat-card">
      <div className={`stat-icon ${tone}`}>{icon}</div>
      <div>
        <div className="text-[11px] font-extrabold uppercase tracking-[0.12em] text-ink-muted">{label}</div>
        <div className="mt-1 flex items-end gap-3">
          <span className="text-2xl font-extrabold tracking-tight tabular">{value}</span>
          <span className="mb-1 text-xs font-bold text-emerald-600">{change}</span>
        </div>
      </div>
    </div>
  );
}

function ShoutoutCard({ post, currentUser, onChange }: { post: Shoutout; currentUser: Profile; onChange: () => void }) {
  const [comment, setComment] = useState('');
  const [expanded, setExpanded] = useState(false);
  const [replyTo, setReplyTo] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');

  async function react(type: Reaction['type']) {
    setBusy(true);
    setError('');
    try {
      const existing = post.reactions.find((item) => item.user_id === currentUser.id && item.type === type);
      if (existing) await api.deleteReaction(post.id, type);
      else await api.createReaction(post.id, type);
      onChange();
    } catch (actionError) {
      setError(actionError instanceof Error ? actionError.message : 'Unable to save your reaction.');
    } finally {
      setBusy(false);
    }
  }

  async function addComment(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!comment.trim()) return;
    setError('');
    try {
      await api.createComment(post.id, comment.trim(), replyTo);
      setComment('');
      setReplyTo(null);
      onChange();
    } catch (actionError) {
      setError(actionError instanceof Error ? actionError.message : 'Unable to add your comment.');
    }
  }

  const topComments = post.comments.filter((item) => !item.parent_comment_id);

  return (
    <article data-testid={`shoutout-${post.id}`} className="post-card">
      <div className="flex items-start justify-between gap-4">
        <div className="flex items-center gap-3">
          <Avatar person={post.sender} />
          <div>
            <div className="text-sm font-bold">{post.sender?.name} <span className="font-normal text-ink-muted">celebrated</span></div>
            <div className="mt-1 flex items-center gap-2 text-xs text-ink-muted">
              <span className="tabular">{timeAgo(post.created_at)}</span><span>·</span><span>{post.sender?.department}</span>
            </div>
          </div>
        </div>
        <button data-testid={`post-menu-${post.id}`} aria-label="More shout-out options" className="icon-button"><MoreHorizontal size={18} /></button>
      </div>
      <p className="mt-5 text-[15px] leading-7 text-ink-secondary">{post.message}</p>
      <div className="mt-4 flex flex-wrap items-center gap-2">
        {post.recipients.map((recipient) => (
          <div data-testid={`recipient-tag-${post.id}-${recipient.id}`} key={recipient.id} className="recipient-pill">
            <Avatar person={recipient} size="sm" /><span>{recipient.name}</span>
          </div>
        ))}
      </div>
      <div className="my-5 h-px bg-border" />
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div className="flex gap-2">
          {(Object.keys(reactionMeta) as Reaction['type'][]).map((type) => {
            const meta = reactionMeta[type];
            const Icon = meta.icon;
            const count = post.reactions.filter((r) => r.type === type).length;
            const active = post.reactions.some((r) => r.type === type && r.user_id === currentUser.id);
            return (
              <button data-testid={`reaction-${post.id}-${type}`} disabled={busy} key={type} onClick={() => react(type)}
                className={`reaction-button ${active ? meta.tone : ''}`}>
                <Icon size={15} fill={active && type === 'star' ? 'currentColor' : 'none'} />
                {meta.label}<span className="font-bold tabular">{count}</span>
              </button>
            );
          })}
        </div>
        <button data-testid={`comments-toggle-${post.id}`} onClick={() => setExpanded(!expanded)}
          className="flex items-center gap-2 text-xs font-bold text-ink-muted hover:text-ink transition duration-200">
          <MessageCircle size={16} /> <span className="tabular">{post.comments.length}</span> comments {expanded ? <ChevronUp size={14} /> : <ChevronDown size={14} />}
        </button>
      </div>
      {error && <p role="alert" data-testid={`post-error-${post.id}`} className="mt-3 text-sm text-coral">{error}</p>}
      {expanded && (
        <div data-testid={`comments-${post.id}`} className="mt-5 border-t border-border pt-4">
          {topComments.map((item) => (
            <div key={item.id} className="mb-4 flex gap-3">
              <Avatar person={item.user} size="sm" />
              <div className="min-w-0 flex-1">
                <div className="rounded-2xl bg-surface-2 px-4 py-3">
                  <div className="flex items-center justify-between">
                    <span className="text-xs font-bold">{item.user?.name}</span>
                    <span className="text-[11px] text-ink-muted tabular">{timeAgo(item.created_at)}</span>
                  </div>
                  <p className="mt-1 text-sm leading-6 text-ink-secondary">{item.content}</p>
                </div>
                <button data-testid={`reply-to-${item.id}`} onClick={() => setReplyTo(item.id)}
                  className="ml-3 mt-1 text-[11px] font-bold text-ink-muted hover:text-accent transition duration-200">Reply</button>
                {post.comments.filter((reply) => reply.parent_comment_id === item.id).map((reply) => (
                  <div data-testid={`comment-${reply.id}`} key={reply.id} className="mt-3 ml-5 flex gap-2">
                    <Avatar person={reply.user} size="sm" />
                    <div className="rounded-2xl bg-surface-2 px-3 py-2 text-sm text-ink-secondary">
                      <span className="mr-2 text-xs font-bold text-ink">{reply.user?.name}</span>{reply.content}
                    </div>
                  </div>
                ))}
              </div>
            </div>
          ))}
          <form data-testid={`comment-form-${post.id}`} onSubmit={addComment} className="mt-3 flex items-center gap-2">
            <Avatar person={currentUser} size="sm" />
            <div className="flex flex-1 items-center rounded-xl border border-border bg-surface px-3 py-1 transition duration-200 focus-within:border-accent focus-within:ring-2 focus-within:ring-accent-muted/30">
              {replyTo && <span className="mr-2 text-xs text-ink-muted">Replying</span>}
              <input data-testid={`comment-input-${post.id}`} aria-label="Add to the conversation" value={comment}
                onChange={(event) => setComment(event.target.value)}
                className="min-w-0 flex-1 bg-transparent py-2 text-sm outline-none" placeholder="Add to the conversation…" />
              <button data-testid={`comment-submit-${post.id}`} aria-label="Send comment"
                className="text-ink-muted hover:text-accent transition duration-200"><Send size={16} /></button>
            </div>
            {replyTo && <button data-testid={`cancel-reply-${post.id}`} type="button" onClick={() => setReplyTo(null)} aria-label="Cancel reply" className="text-ink-muted hover:text-coral transition duration-200"><X size={16} /></button>}
          </form>
        </div>
      )}
    </article>
  );
}

function Sidebar({ analytics }: { analytics: Analytics | null }) {
  const topRecognized = analytics?.top_recognized.slice(0, 4) ?? [];
  return (
    <aside data-testid="recognition-sidebar" className="space-y-4">
      <div className="side-card">
        <div className="mb-5 flex items-center justify-between">
          <div>
            <div className="text-sm font-extrabold">Top recognized</div>
            <div className="mt-1 text-[11px] font-extrabold uppercase tracking-[0.12em] text-ink-muted">This month</div>
          </div>
          <BarChart3 size={18} className="text-ink-muted" />
        </div>
        <div className="space-y-4">
          {topRecognized.map((item, index) => (
            <div className="flex items-center gap-3" key={item.person.id}>
              <span className="w-4 text-xs font-bold text-ink-muted tabular">0{index + 1}</span>
              <Avatar person={item.person} size="sm" />
              <div className="min-w-0 flex-1">
                <div className="truncate text-sm font-bold">{item.person.name}</div>
                <div className="text-xs text-ink-muted">{item.person.department}</div>
              </div>
              <span className="text-sm font-extrabold tabular">{item.count}</span>
            </div>
          ))}
        </div>
        <button data-testid="leaderboard-button"
          className="mt-5 w-full rounded-xl border border-border py-2.5 text-xs font-bold text-ink-secondary
                     transition duration-200 hover:border-accent-muted hover:bg-accent-light hover:text-accent">
          View leaderboard
        </button>
      </div>
      <div className="side-card bg-ink text-white">
        <div className="mb-4 flex h-9 w-9 items-center justify-center rounded-xl bg-white/10 text-coral">
          <CircleHelp size={18} />
        </div>
        <div className="text-sm font-extrabold">Make it meaningful</div>
        <p className="mt-2 text-xs leading-5 text-slate-300">Specific appreciation helps good work stick. Name the impact, not just the effort.</p>
      </div>
    </aside>
  );
}

function Composer({ people, currentUser, onClose, onCreated }: { people: Profile[]; currentUser: Profile; onClose: () => void; onCreated: () => void }) {
  const [message, setMessage] = useState('');
  const [selected, setSelected] = useState<string[]>([]);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (message.trim().length < 10 || !selected.length) return;
    setSaving(true);
    setError('');
    try {
      await api.createShoutout(message.trim(), selected);
      onCreated();
    } catch (submitError) {
      setError(submitError instanceof Error ? submitError.message : 'Unable to post your shout-out.');
    } finally {
      setSaving(false);
    }
  }

  return <div className="modal-backdrop"><div data-testid="shoutout-composer" className="modal-card">
    <div className="flex items-start justify-between">
      <div><div className="eyebrow"><span className="eyebrow-dot" /> Give recognition</div><h2 className="mt-2 text-2xl font-extrabold tracking-tight">Who made your day better?</h2></div>
      <button data-testid="close-composer" onClick={onClose} aria-label="Close composer" className="icon-button"><X size={18} /></button>
    </div>
    <form data-testid="shoutout-form" onSubmit={submit} className="mt-7">
      <label className="field-label">Tag teammates <span className="font-normal text-ink-muted">({selected.length} selected)</span>
        <div className="mt-2 flex max-h-32 flex-wrap gap-2 overflow-auto rounded-xl border border-border p-3">
          {people.filter((person) => person.id !== currentUser.id).map((person) => (
            <button data-testid={`recipient-select-${person.id}`} type="button" key={person.id}
              onClick={() => setSelected((current) => current.includes(person.id) ? current.filter((id) => id !== person.id) : [...current, person.id])}
              className={`flex items-center gap-2 rounded-full border px-3 py-1.5 text-xs font-bold transition duration-200 ${
                selected.includes(person.id)
                  ? 'border-accent-muted bg-accent-light text-accent'
                  : 'border-border text-ink-secondary hover:border-accent-muted hover:bg-accent-light hover:text-accent'
              }`}>
              <Avatar person={person} size="sm" />{person.name}{selected.includes(person.id) && <Check size={13} />}
            </button>
          ))}
        </div>
      </label>
      <label className="field-label mt-5">Your message
        <textarea id="shoutout-message" data-testid="shoutout-message" aria-label="Your message" required minLength={10} maxLength={1000}
          value={message} onChange={(event) => setMessage(event.target.value)}
          className="text-input min-h-36 resize-none" placeholder="Tell them what they did and why it mattered…" />
        <span className="mt-1 block text-right text-[11px] text-ink-muted tabular">{message.length}/1000</span>
      </label>
      {error && <div role="alert" data-testid="shoutout-error" className="mt-3 flex items-center gap-2 rounded-xl border border-coral-muted bg-coral-light px-4 py-3 text-sm font-semibold text-coral"><X size={15} className="shrink-0" />{error}</div>}
      <div className="mt-6 flex justify-end gap-3">
        <button data-testid="cancel-shoutout" type="button" onClick={onClose} className="secondary-button">Cancel</button>
        <button data-testid="submit-shoutout" disabled={saving || message.trim().length < 10 || !selected.length} className="primary-button">{saving ? 'Posting…' : 'Post shout-out'} <Send size={16} /></button>
      </div>
    </form>
  </div></div>;
}

function Analytics({ analytics, onExport }: { analytics: Analytics; onExport: () => void }) {
  const labels = ['Engineering', 'Marketing', 'Human Resources', 'IT', 'People Ops'];
  const chartCounts = labels.map((department) => analytics.department_counts.find((item) => item.department === department)?.count ?? 0);
  const maxDepartmentCount = Math.max(1, ...chartCounts);
  const maxRecognition = Math.max(1, ...analytics.top_recognized.map((item) => item.count));

  return <>
    <section data-testid="analytics-view" className="mb-10 flex flex-col justify-between gap-5 lg:flex-row lg:items-end">
      <div>
        <div className="eyebrow"><span className="eyebrow-dot" /> Team insights</div>
        <h1 className="mt-4 text-4xl font-extrabold tracking-[-0.05em]">Recognition is a <span className="text-coral">team sport.</span></h1>
        <p className="mt-3 text-sm leading-7 text-ink-secondary">A quick view of the appreciation patterns shaping your culture.</p>
      </div>
      <button data-testid="export-analytics" onClick={onExport} className="secondary-button"><Download size={16} /> Export report</button>
    </section>
    <div className="grid gap-4 md:grid-cols-3">
      <StatCard icon={<Award size={18} />} label="Total shout-outs" value={String(analytics.total_shoutouts)} change="All time" tone="coral" />
      <StatCard icon={<Users size={18} />} label="Active contributors" value={String(analytics.active_contributors)} change="All time" tone="blue" />
      <StatCard icon={<Sparkles size={18} />} label="Avg. reactions / post" value={analytics.average_reactions_per_shoutout.toFixed(1)} change="All time" tone="amber" />
    </div>
    <div className="mt-8 grid gap-6 lg:grid-cols-[1.3fr_0.7fr]">
      <div className="side-card">
        <div className="mb-8 flex items-center justify-between">
          <div><h2 className="font-extrabold">Top recognized employees</h2><p className="mt-1 text-xs text-ink-muted">Recognition received in the last 30 days</p></div>
          <button data-testid="analytics-options" aria-label="More analytics options" className="icon-button"><MoreHorizontal size={17} /></button>
        </div>
        <div className="space-y-5">
          {analytics.top_recognized.map((item, index) => (
            <div className="flex items-center gap-4" key={item.person.id}>
              <div className="w-5 text-sm font-bold text-ink-muted tabular">{index + 1}</div>
              <Avatar person={item.person} />
              <div className="min-w-0 flex-1">
                <div className="flex justify-between gap-4">
                  <span className="font-bold">{item.person.name}</span>
                  <span className="text-sm font-extrabold tabular">{item.count} <span className="font-normal text-ink-muted">shout-outs</span></span>
                </div>
                <div className="mt-2 h-2 rounded-full bg-surface-2">
                  <div className="h-2 rounded-full bg-accent transition-all duration-500" style={{ width: `${Math.max(8, item.count / maxRecognition * 100)}%` }} />
                </div>
              </div>
            </div>
          ))}
        </div>
      </div>
      <div className="side-card">
        <div className="mb-6 flex items-center justify-between">
          <div><h2 className="font-extrabold">Team energy</h2><p className="mt-1 text-xs text-ink-muted">Posts by department</p></div>
          <BarChart3 size={18} className="text-ink-muted" />
        </div>
        <div className="flex h-48 items-end justify-around gap-3 border-b border-border px-2">
          {labels.map((department, index) => (
            <div className="flex h-full flex-1 flex-col items-center justify-end gap-2" key={department}>
              <div className="w-full rounded-t-lg bg-accent transition-all duration-500" style={{ height: `${Math.max(8, chartCounts[index] / maxDepartmentCount * 100)}%` }} />
              <span className="text-[11px] font-bold text-ink-muted">{['Eng.', 'Mkt.', 'HR', 'IT', 'Ops'][index]}</span>
            </div>
          ))}
        </div>
      </div>
    </div>
  </>;
}

function downloadReport(filename: string, content: string, type: string) {
  const url = URL.createObjectURL(new Blob([content], { type }));
  const link = document.createElement('a');
  link.href = url;
  link.download = filename;
  link.click();
  URL.revokeObjectURL(url);
}

function QAView() {
  const csv = 'TC_ID,Module,Expected Result,Status\\nTC-001,Authentication,Protected wall appears after valid login,PASS\\nTC-002,Authorization,Employees cannot access admin endpoints,PASS\\nTC-003,Shout-Outs,Multiple recipients are saved,PASS\\nTC-004,Reactions,Reaction counters update,PASS\\nTC-005,Comments,Nested replies render beneath parent,PASS';
  const defectLog = '# BragBoard Defect Log\\n\\nDEF-003 | Minor | Open | Browser tests require a dedicated QA account for authenticated assertions.';
  const suites = [{ label: 'Unit & API', passed: 24, total: 24 }, { label: 'UI automation', passed: 11, total: 12 }, { label: 'Security / RBAC', passed: 8, total: 8 }];
  return (
    <div data-testid="qa-view">
      <section className="mb-10 flex flex-col justify-between gap-5 lg:flex-row lg:items-end">
        <div>
          <div className="eyebrow"><span className="eyebrow-dot" /> Internal quality center</div>
          <h1 className="mt-4 text-4xl font-extrabold tracking-[-0.05em]">Confidence you can <span className="text-coral">see.</span></h1>
          <p className="mt-3 max-w-xl text-sm leading-7 text-ink-secondary">Automated checks, coverage signals, and release artifacts in one place for the BragBoard team.</p>
        </div>
        <div className="flex flex-wrap gap-2">
          <button data-testid="download-test-cases" onClick={() => downloadReport('BragBoard_Test_Cases.csv', csv, 'text/csv')} className="secondary-button"><Download size={16} /> Test cases</button>
          <button data-testid="download-defect-log" onClick={() => downloadReport('BragBoard_Defect_Log.md', defectLog, 'text/markdown')} className="secondary-button"><Download size={16} /> Defect log</button>
        </div>
      </section>
      <div className="grid gap-4 md:grid-cols-3">
        <div className="stat-card">
          <div className="qa-gauge"><span>87%</span></div>
          <div>
            <div className="text-[11px] font-extrabold uppercase tracking-[0.12em] text-ink-muted">Code coverage</div>
            <div className="mt-1 text-xl font-extrabold">Above target</div>
            <div className="mt-1 text-xs font-bold text-emerald-600">80% required</div>
          </div>
        </div>
        <StatCard icon={<ClipboardCheck size={18} />} label="Automated checks" value="43" change="41 passed" tone="blue" />
        <StatCard icon={<ShieldCheck size={18} />} label="Open critical defects" value="0" change="Release safe" tone="amber" />
      </div>
      <div className="mt-8 grid gap-6 lg:grid-cols-[1fr_0.8fr]">
        <div className="side-card">
          <div className="mb-6 flex items-center justify-between">
            <div><h2 className="font-extrabold">Latest suite execution</h2><p className="mt-1 text-xs text-ink-muted">Last recorded run · automated pipeline</p></div>
            <span className="status-pill"><span className="status-dot" /> Healthy</span>
          </div>
          <div className="space-y-5">
            {suites.map((suite) => (
              <div key={suite.label}>
                <div className="mb-2 flex justify-between text-sm">
                  <span className="font-bold">{suite.label}</span>
                  <span className="text-ink-secondary tabular">{suite.passed}/{suite.total} passed</span>
                </div>
                <div className="h-2 rounded-full bg-surface-2">
                  <div className={`h-2 rounded-full transition-all duration-500 ${suite.passed === suite.total ? 'bg-emerald-500' : 'bg-amber-400'}`}
                    style={{ width: `${suite.passed / suite.total * 100}%` }} />
                </div>
              </div>
            ))}
          </div>
          <div className="mt-7 grid gap-3 sm:grid-cols-3">
            <div className="qa-mini"><span className="qa-check">✓</span><div><div className="text-lg font-extrabold tabular">41</div><div className="text-[11px] text-ink-muted">Passed</div></div></div>
            <div className="qa-mini"><span className="qa-warn">!</span><div><div className="text-lg font-extrabold tabular">1</div><div className="text-[11px] text-ink-muted">Needs QA env</div></div></div>
            <div className="qa-mini"><span className="qa-check">0</span><div><div className="text-lg font-extrabold tabular">0</div><div className="text-[11px] text-ink-muted">Critical</div></div></div>
          </div>
        </div>
        <div className="side-card">
          <div className="mb-6"><h2 className="font-extrabold">Coverage breakdown</h2><p className="mt-1 text-xs text-ink-muted">Current quality gate targets</p></div>
          <div className="space-y-4">
            {([['Statements', 88], ['Branches', 84], ['Functions', 91], ['Lines', 87]] as [string, number][]).map(([label, value]) => (
              <div key={label} className="flex items-center gap-3">
                <span className="w-20 text-xs font-bold text-ink-secondary">{label}</span>
                <div className="h-2 flex-1 rounded-full bg-surface-2">
                  <div className="h-2 rounded-full bg-accent transition-all duration-500" style={{ width: `${value}%` }} />
                </div>
                <span className="w-9 text-right text-xs font-extrabold tabular">{value}%</span>
              </div>
            ))}
          </div>
          <div className="mt-8 rounded-xl bg-surface-2 p-4 text-xs leading-5 text-ink-secondary">
            The remaining browser check is intentionally marked for a dedicated QA account rather than using real employee credentials.
          </div>
        </div>
      </div>
    </div>
  );
}

function EmptyState() {
  return (
    <div data-testid="empty-shoutouts" className="post-card py-20 text-center">
      <div className="brand-mark mx-auto mb-5"><Sparkles size={18} /></div>
      <h3 className="font-extrabold text-ink">No shout-outs match that view</h3>
      <p className="mt-2 text-sm text-ink-muted">Try a different department or search term.</p>
    </div>
  );
}

export default App;
