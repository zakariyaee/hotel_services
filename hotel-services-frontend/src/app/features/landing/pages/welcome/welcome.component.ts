import { Component, ElementRef, HostListener, OnDestroy, afterNextRender, inject, viewChild, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-welcome',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './welcome.component.html',
  styleUrl: './welcome.component.scss',
})
export class WelcomeComponent implements OnDestroy {
  private readonly host = inject(ElementRef<HTMLElement>);
  private readonly motion = matchMedia('(prefers-reduced-motion: reduce)');
  readonly videoEnabled = signal(!this.motion.matches);
  readonly playing = signal(false);
  private frame = 0;
  private readonly onMotionChange = () => this.videoEnabled.set(!this.motion.matches);

  constructor() {
    afterNextRender(() => {
      this.motion.addEventListener('change', this.onMotionChange);
      this.updateScene();
    });
  }

  @HostListener('window:scroll')
  @HostListener('window:resize')
  updateScene() {
    if (this.frame) return;
    this.frame = requestAnimationFrame(() => {
      const page = this.host.nativeElement;
      const viewport = document.scrollingElement ?? document.documentElement;
      const distance = viewport.scrollHeight - viewport.clientHeight;
      const offset = viewport.scrollTop;
      const progress = distance <= 0 || offset <= 0 ? 0
        : offset >= distance - 0.5 ? 1 : offset / distance;
      page.style.setProperty('--turn', (progress * 360) + 'deg');
      page.style.setProperty('--zoom', String(1 + progress * .16));
      this.frame = 0;
    });
  }

  private readonly movie = viewChild<ElementRef<HTMLVideoElement>>('movie');

  toggleVideo() {
    const video = this.movie()?.nativeElement;
    if (!video) return;
    if (video.paused) void video.play().catch(() => this.playing.set(false));
    else video.pause();
  }

  ngOnDestroy() {
    this.motion.removeEventListener('change', this.onMotionChange);
    cancelAnimationFrame(this.frame);
  }
}
