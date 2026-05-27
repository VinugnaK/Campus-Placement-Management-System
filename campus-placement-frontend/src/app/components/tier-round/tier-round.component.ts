import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { TierRoundService } from '../../services/tier-round.service';
import { Round } from '../../models/round.model';
import { TierRound, RoundInTier } from '../../models/tier-round.model';
import { CreateTierRequest } from '../../models/tier-request.model';

@Component({
  selector: 'app-tier-round',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './tier-round.component.html',
  styleUrls: ['./tier-round.component.css']
})
export class TierRoundComponent implements OnInit {

  rounds: Round[] = [];
  newRoundName: string = '';
  roundSearchText: string = '';
  showRoundForm: boolean = false;
  editMode: boolean = false;
  selectedRoundId: number | null = null;

  activeTab: string = 'rounds';

  tierRounds: TierRound[] = [];
  tierSearchText: string = '';
  newTierNumber: number | null = null;

  showCreateTierPanel: boolean = false;
  selectedTierId: number | null = null;
  selectedRoundIdForTier: number | null = null;
  draggedRoundId: number | null = null;
  dragOverRoundId: number | null = null;

  constructor(
    private service: TierRoundService,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadRounds();
    this.loadTierRounds();
  }

  // ── ROUNDS ──

  loadRounds() {
    this.service.getRounds().subscribe({
      next: (data: Round[]) => {
        this.rounds = data;
        this.cdr.detectChanges();
      },
      error: (err: any) => console.error('GET ROUNDS ERROR:', err)
    });
  }

  createRound() {
    if (!this.newRoundName.trim()) return;
    this.service.createRound({ roundName: this.newRoundName }).subscribe({
      next: () => {
        this.newRoundName = '';
        this.showRoundForm = false;
        this.loadRounds();
      },
      error: (err: any) => console.error('CREATE ROUND ERROR:', err)
    });
  }

  editRound(round: Round) {
    if (!round.id) return;
    this.showRoundForm = true;
    this.editMode = true;
    this.selectedRoundId = round.id;
    this.newRoundName = round.roundName;
  }

  updateRound() {
    if (this.selectedRoundId === null) return;
    this.service.updateRound(this.selectedRoundId, { roundName: this.newRoundName }).subscribe({
      next: () => { this.cancelEdit(); this.loadRounds(); },
      error: (err: any) => console.error('UPDATE ROUND ERROR:', err)
    });
  }

  openCreateRoundForm() {
    this.showRoundForm = true;
    this.editMode = false;
    this.selectedRoundId = null;
    this.newRoundName = '';
  }

  cancelEdit() {
    this.showRoundForm = false;
    this.editMode = false;
    this.newRoundName = '';
    this.selectedRoundId = null;
  }

  get filteredRounds(): Round[] {
    const query = this.roundSearchText.trim().toLowerCase();
    if (!query) {
      return this.rounds;
    }

    return this.rounds.filter((round) =>
      round.roundName.toLowerCase().includes(query)
    );
  }

  // ── TIERS ──
loadTierRounds() {
  this.service.getTierRounds().subscribe({
    next: (data: TierRound[]) => {
      data.forEach(tier => {
        if (!tier.rounds) tier.rounds = [];
        tier.rounds.sort((a: any, b: any) => a.roundOrder - b.roundOrder);
      });
      this.tierRounds = [...data];
      this.cdr.detectChanges();
    },
    error: (err: any) => console.error('GET TIERS ERROR:', err)
  });
}

  get filteredTierRounds(): TierRound[] {
    const query = this.tierSearchText.trim().toLowerCase();
    if (!query) {
      return this.tierRounds;
    }

    return this.tierRounds.filter((tier) => {
      const tierLabel = `tier ${tier.tierNumber}`.toLowerCase();
      const roundNames = (tier.rounds || [])
        .map((round) => round.roundName.toLowerCase())
        .join(' ');

      return tierLabel.includes(query) || roundNames.includes(query);
    });
  }

  switchTab(tab: string) {
    this.activeTab = tab;
    if (tab === 'mapping') this.loadTierRounds();
  }

  openCreateTierPanel() { this.showCreateTierPanel = true; }

  closeCreateTierPanel() {
    this.showCreateTierPanel = false;
    this.newTierNumber = null;
  }

  createTier() {
    if (!this.newTierNumber) return;
    const body: CreateTierRequest = { tierNumber: this.newTierNumber };
    this.service.createTier(body).subscribe({
      next: () => {
        this.closeCreateTierPanel();
        this.loadTierRounds();
      },
      error: (err: any) => {
        console.error('CREATE TIER ERROR:', err);
        alert(err.error?.message || 'Error creating tier');
      }
    });
  }

  deleteTier(tierId: number) {
    if (!confirm('Are you sure you want to delete this tier?')) return;
    this.service.deleteTier(tierId).subscribe({
      next: () => this.loadTierRounds(),
      error: (err: any) => {
        console.error('DELETE TIER ERROR:', err);
        alert(err.error?.message || 'Cannot delete tier');
      }
    });
  }

  openAddRound(tierId: number) {
    this.selectedTierId = tierId;
    this.selectedRoundIdForTier = null;
  }

  addRoundToTier() {
    if (!this.selectedTierId || !this.selectedRoundIdForTier) return;
    this.service.addRoundToTier(this.selectedTierId, this.selectedRoundIdForTier).subscribe({
      next: () => {
        this.selectedTierId = null;
        this.selectedRoundIdForTier = null;
        this.loadTierRounds();
      },
      error: (err: any) => console.error('ADD ROUND ERROR:', err)
    });
  }

  deleteRoundFromTier(tierId: number, round: any) {
    this.service.deleteRoundFromTier(tierId, round.tierRoundId).subscribe({
      next: () => this.loadTierRounds(),
      error: (err: any) => console.error('DELETE ROUND ERROR:', err)
    });
  }

  // ── DRAG AND DROP ──

  onDragStart(round: RoundInTier) {
    this.draggedRoundId = round.tierRoundId;
  }

  onDragEnd() {
    this.resetDragState();
  }

  onDragOver(event: DragEvent, round: RoundInTier) {
    event.preventDefault();
    this.dragOverRoundId = round.tierRoundId;
  }

  onDrop(event: DragEvent, tier: TierRound, targetRound: RoundInTier) {
    event.preventDefault();

    if (this.draggedRoundId === null || this.draggedRoundId === targetRound.tierRoundId) {
      this.resetDragState();
      return;
    }

    const sourceIndex = tier.rounds.findIndex((round) => round.tierRoundId === this.draggedRoundId);
    const targetIndex = tier.rounds.findIndex((round) => round.tierRoundId === targetRound.tierRoundId);

    if (sourceIndex === -1 || targetIndex === -1) {
      this.resetDragState();
      return;
    }

    const reorderedRounds = [...tier.rounds];
    const [movedRound] = reorderedRounds.splice(sourceIndex, 1);
    reorderedRounds.splice(targetIndex, 0, movedRound);

    this.applyRoundOrderUpdate(tier, reorderedRounds);
  }

  private applyRoundOrderUpdate(tier: TierRound, rounds: RoundInTier[]) {
    tier.rounds = rounds.map((round, index) => ({
      ...round,
      roundOrder: index + 1
    }));

    this.tierRounds = [...this.tierRounds];
    this.cdr.detectChanges();

    const roundIds = tier.rounds.map((round) => round.tierRoundId);

    this.service.updateRoundOrder(tier.tierId, roundIds).subscribe({
      next: () => this.resetDragState(),
      error: (err: any) => {
        console.error('ORDER UPDATE FAILED:', err);
        this.resetDragState();
        this.loadTierRounds();
      }
    });
  }

  private resetDragState() {
    this.draggedRoundId = null;
    this.dragOverRoundId = null;
  }

  goBack() {
    this.router.navigate(['/home']);
  }
}
