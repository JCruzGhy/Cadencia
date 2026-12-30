package dev.cadencia.work;

public final class ClientWork {
	public static final int THREADS = Math.clamp(Integer.getInteger("cadencia.workers", 2), 0, 6);
	public static final Workers POOL = new Workers(THREADS);
	public static final boolean PARTICLES = THREADS > 0 && Boolean.getBoolean("cadencia.particles");
	public static final boolean ITEMS = THREADS > 0 && Boolean.getBoolean("cadencia.items");

	private ClientWork() {
	}
}
