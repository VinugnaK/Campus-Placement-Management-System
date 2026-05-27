export interface TierRound {
  tierId: number; 
  tierNumber: number;
  totalRounds: number;
  rounds: RoundInTier[];
}

export interface RoundInTier {
   tierId: number; 
  tierNumber: number;
  tierRoundId: number;  
  roundName: string;
  roundOrder: number;
}
