import { Canvas, useFrame } from '@react-three/fiber';
import { ContactShadows, Grid, OrbitControls } from '@react-three/drei';
import { useMemo, useRef } from 'react';
import type { Group } from 'three';
import type { SceneObject } from '../lib/types';

function MovingHead({
  position,
  color,
  intensity,
  index,
}: {
  position: [number, number, number];
  color: string;
  intensity: number;
  index: number;
}) {
  const head = useRef<Group>(null);
  const beam = useRef<Group>(null);
  useFrame(({ clock }) => {
    const t = clock.getElapsedTime();
    const sway = Math.sin(t * 0.65 + index * 0.7) * 0.42;
    const sweep = Math.cos(t * 0.42 + index * 0.5) * 0.3;
    if (head.current) {
      head.current.rotation.z = sway;
      head.current.rotation.x = sweep;
    }
    if (beam.current) {
      beam.current.rotation.y = Math.sin(t * 0.35 + index) * 0.5;
      beam.current.rotation.z = Math.cos(t * 0.28 + index) * 0.35;
    }
  });

  const opacity = Math.max(0.04, (intensity / 100) * 0.34);

  return (
    <group position={position}>
      <mesh position={[0, 0.28, 0]} castShadow>
        <cylinderGeometry args={[0.16, 0.22, 0.3, 16]} />
        <meshStandardMaterial color="#11131c" metalness={0.7} roughness={0.35} />
      </mesh>
      <mesh position={[0, 0.52, 0]}>
        <boxGeometry args={[0.5, 0.12, 0.24]} />
        <meshStandardMaterial color="#1b1f2d" metalness={0.8} roughness={0.3} />
      </mesh>
      <group ref={head} position={[0, 0.42, 0]}>
        <mesh castShadow>
          <cylinderGeometry args={[0.2, 0.16, 0.42, 18]} />
          <meshStandardMaterial color="#0b0d14" metalness={0.9} roughness={0.2} />
        </mesh>
        <mesh position={[0, -0.24, 0]}>
          <cylinderGeometry args={[0.13, 0.13, 0.06, 18]} />
          <meshStandardMaterial color={color} emissive={color} emissiveIntensity={1.4} />
        </mesh>
        <group ref={beam} position={[0, -0.28, 0]}>
          <mesh position={[0, -4.4, 0]}>
            <coneGeometry args={[1.4, 9, 26, 1, true]} />
            <meshBasicMaterial color={color} transparent opacity={opacity} depthWrite={false} side={2} />
          </mesh>
          <mesh position={[0, -4.4, 0]}>
            <coneGeometry args={[0.42, 9, 20, 1, true]} />
            <meshBasicMaterial color="#ffffff" transparent opacity={opacity * 0.5} depthWrite={false} side={2} />
          </mesh>
        </group>
      </group>
      <pointLight position={[0, -2, 0]} color={color} intensity={intensity / 12} distance={14} decay={2} />
    </group>
  );
}

function Truss({ position, length, rotation = 0, color = '#2a2f42' }: { position: [number, number, number]; length: number; rotation?: number; color?: string }) {
  return (
    <group position={position} rotation={[0, rotation, 0]}>
      <mesh castShadow>
        <boxGeometry args={[length, 0.28, 0.28]} />
        <meshStandardMaterial color={color} metalness={0.85} roughness={0.3} />
      </mesh>
      <mesh position={[0, 0.26, 0]}>
        <boxGeometry args={[length, 0.05, 0.05]} />
        <meshStandardMaterial color="#3c435d" metalness={0.9} roughness={0.25} />
      </mesh>
      <mesh position={[0, -0.26, 0]}>
        <boxGeometry args={[length, 0.05, 0.05]} />
        <meshStandardMaterial color="#3c435d" metalness={0.9} roughness={0.25} />
      </mesh>
    </group>
  );
}

function StageSet({ accent, intensity }: { accent: string; intensity: number }) {
  const heads = useMemo(() => {
    const palette = [accent, '#22d3ee', '#ff3d81', '#ffb020', '#5cf2a4'];
    return Array.from({ length: 10 }).map((_, index) => {
      const row = index < 5 ? 0 : 1;
      const col = index % 5;
      return {
        position: [-8 + col * 4, 7.6, row === 0 ? -5.2 : 2.2] as [number, number, number],
        color: palette[index % palette.length],
        index,
      };
    });
  }, [accent]);

  return (
    <group>
      <mesh position={[0, 0.35, 0]} receiveShadow castShadow>
        <boxGeometry args={[22, 0.7, 12]} />
        <meshStandardMaterial color="#0b0d14" metalness={0.5} roughness={0.6} />
      </mesh>
      <mesh position={[0, 0.72, 0]} receiveShadow>
        <boxGeometry args={[21.4, 0.06, 11.4]} />
        <meshStandardMaterial color="#141726" metalness={0.7} roughness={0.45} />
      </mesh>
      <mesh position={[0, 0.78, -5.83]}>
        <boxGeometry args={[21.4, 0.14, 0.1]} />
        <meshStandardMaterial color={accent} emissive={accent} emissiveIntensity={1.6} />
      </mesh>
      <mesh position={[-10.83, 0.78, 0]}>
        <boxGeometry args={[0.1, 0.14, 11.4]} />
        <meshStandardMaterial color={accent} emissive={accent} emissiveIntensity={1.1} />
      </mesh>
      <mesh position={[10.83, 0.78, 0]}>
        <boxGeometry args={[0.1, 0.14, 11.4]} />
        <meshStandardMaterial color={accent} emissive={accent} emissiveIntensity={1.1} />
      </mesh>

      {[-9, -4.5, 0, 4.5, 9].map((x) => (
        <mesh key={x} position={[x, 4.2, -6]} castShadow>
          <boxGeometry args={[0.18, 8.4, 0.18]} />
          <meshStandardMaterial color="#232838" metalness={0.8} roughness={0.35} />
        </mesh>
      ))}
      <Truss position={[0, 7.9, -5.2]} length={21} />
      <Truss position={[0, 7.9, 2.2]} length={18} color="#262c3f" />
      <Truss position={[-9.4, 7.9, -1.5]} length={13.4} rotation={Math.PI / 2} />
      <Truss position={[9.4, 7.9, -1.5]} length={13.4} rotation={Math.PI / 2} />

      {heads.map((head) => (
        <MovingHead key={head.index} position={head.position} color={head.color} intensity={intensity} index={head.index} />
      ))}

      <mesh position={[0, 3.4, -6.2]}>
        <boxGeometry args={[20, 5.2, 0.2]} />
        <meshStandardMaterial color="#05060c" roughness={0.9} />
      </mesh>
      <mesh position={[0, 1.1, -6.05]}>
        <boxGeometry args={[16, 1.4, 0.05]} />
        <meshStandardMaterial color={accent} emissive={accent} emissiveIntensity={0.25} transparent opacity={0.4} />
      </mesh>

      {[-8, -4, 0, 4, 8].map((x, i) => (
        <group key={x} position={[x, 0.9, 5.5]}>
          <mesh position={[0, 0.5, 0]} castShadow>
            <cylinderGeometry args={[0.34, 0.42, 0.2, 14]} />
            <meshStandardMaterial color="#171b27" metalness={0.6} roughness={0.5} />
          </mesh>
          <mesh position={[0, 1.25, 0]}>
            <capsuleGeometry args={[0.3, 0.55, 6, 12]} />
            <meshStandardMaterial color={i % 2 === 0 ? '#20263a' : '#1a1f30'} roughness={0.7} />
          </mesh>
        </group>
      ))}
    </group>
  );
}

function SceneObjects({ objects }: { objects: SceneObject[] }) {
  return (
    <group>
      {objects.map((object) => {
        if (object.hidden) return null;
        const position: [number, number, number] = [object.position?.x ?? 0, object.position?.y ?? 0.5, object.position?.z ?? 0];
        const rotation: [number, number, number] = [
          ((object.rotation?.x ?? 0) * Math.PI) / 180,
          ((object.rotation?.y ?? 0) * Math.PI) / 180,
          ((object.rotation?.z ?? 0) * Math.PI) / 180,
        ];
        const size: [number, number, number] = [
          object.width ?? object.scale?.x ?? 1,
          object.height ?? object.scale?.y ?? 1,
          object.depth ?? object.scale?.z ?? 1,
        ];
        const color = object.colorHex ?? '#7c5cff';
        return (
          <group key={object.id} position={position} rotation={rotation}>
            <mesh castShadow receiveShadow>
              <boxGeometry args={size} />
              <meshStandardMaterial color={color} metalness={0.45} roughness={0.45} transparent opacity={object.locked ? 0.85 : 0.95} />
            </mesh>
            <mesh>
              <boxGeometry args={[size[0] * 1.01, Math.max(0.025, size[1] * 0.02), size[2] * 1.01]} />
              <meshStandardMaterial color={color} emissive={color} emissiveIntensity={1.2} />
            </mesh>
          </group>
        );
      })}
    </group>
  );
}

export function StageScene({
  accent = '#7c5cff',
  intensity = 78,
  objects = [],
  className,
  showAudience = true,
}: {
  accent?: string;
  intensity?: number;
  objects?: SceneObject[];
  className?: string;
  showAudience?: boolean;
}) {
  return (
    <div className={className ?? 'stage-canvas'}>
      <Canvas shadows dpr={[1, 1.75]} camera={{ position: [16, 11, 19], fov: 40 }} gl={{ antialias: true, alpha: true }}>
        <color attach="background" args={['#05060a']} />
        <fog attach="fog" args={['#05060a', 24, 52]} />
        <ambientLight intensity={0.42} />
        <directionalLight position={[12, 18, 10]} intensity={1.1} color="#dfe5ff" castShadow />
        <pointLight position={[-12, 6, 6]} intensity={22} color={accent} distance={30} decay={2} />
        <pointLight position={[12, 5, -6]} intensity={18} color="#22d3ee" distance={26} decay={2} />
        <spotLight position={[0, 14, 8]} angle={0.5} penumbra={0.6} intensity={55} color="#ffffff" castShadow />
        <StageSet accent={accent} intensity={intensity} />
        {objects.length > 0 && <SceneObjects objects={objects} />}
        {showAudience && (
          <mesh position={[0, 0.02, 11]} rotation={[-Math.PI / 2, 0, 0]} receiveShadow>
            <planeGeometry args={[26, 14]} />
            <meshStandardMaterial color="#0a0c14" roughness={0.95} />
          </mesh>
        )}
        <Grid
          position={[0, 0.01, 0]}
          args={[60, 60]}
          cellSize={1}
          cellThickness={0.5}
          cellColor="#1b2133"
          sectionSize={5}
          sectionThickness={1}
          sectionColor="#2a3350"
          fadeDistance={48}
          fadeStrength={1.4}
          infiniteGrid
        />
        <ContactShadows position={[0, 0.02, 0]} opacity={0.55} scale={42} blur={2.4} far={14} />
        <OrbitControls
          makeDefault
          enablePan
          minDistance={8}
          maxDistance={44}
          maxPolarAngle={Math.PI / 2.05}
          target={[0, 3, 0]}
        />
      </Canvas>
      <div className="canvas-overlay">
        <span className="canvas-chip">SIMULATED PREVIEW</span>
        <span className="canvas-hint">drag to orbit · scroll to zoom</span>
      </div>
    </div>
  );
}
