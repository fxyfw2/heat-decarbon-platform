import * as THREE from 'three'
import { CSS2DObject, CSS2DRenderer } from 'three/examples/jsm/renderers/CSS2DRenderer.js'
import {
  DEVICE_KIND_BY_TYPE,
  SCENE_AREA_LABELS,
  SCENE_NODES,
  SCENE_PIPES,
  deviceStatusMeta,
  type SceneNodeKind,
  type SceneNodeLayout
} from '@/config/scene'
import type { SceneDevice, SceneSnapshot } from '@/types/scene'
import { formatScenePoint } from '@/utils/scene'

/**
 * 正交相机纵向可视高度；窗口缩放只改变左右视锥，保持等距比例不变形。
 */
const VIEW_SIZE = 13.5

const KIND_HEIGHT: Record<SceneNodeKind, number> = {
  pump: 0.9,
  heatPump: 1.45,
  boiler: 2.05,
  aux: 1.0,
  tank: 2.2,
  heatExchanger: 1.15,
  wasteHeat: 1.5,
  meter: 0.9
}

interface DeviceVisual {
  group: THREE.Group
  label: CSS2DObject
  labelName: HTMLElement
  labelValue: HTMLElement
  materials: THREE.MeshStandardMaterial[]
}

export interface PlantSceneRendererOptions {
  onClickDevice: (code: string) => void
  onUnsupported: () => void
}

/**
 * 运行总览 3D 组态渲染器：设备几何、管线、CSS2D 标注与点击命中。
 *
 * <p>只负责 Three.js 场景与快照渲染，不读取接口、不管理弹窗；Vue 组件负责
 * 数据加载与设备详情，二者通过 {@link update} 与 {@link PlantSceneRendererOptions}
 * 交互。设备坐标来自 `config/scene.ts`，后端只提供状态与测点值。</p>
 */
export class PlantSceneRenderer {
  private scene: THREE.Scene | null = null

  private camera: THREE.OrthographicCamera | null = null

  private renderer: THREE.WebGLRenderer | null = null

  private labelRenderer: CSS2DRenderer | null = null

  private resizeObserver: ResizeObserver | null = null

  private frameId = 0

  private readonly visuals = new Map<string, DeviceVisual>()

  private readonly raycaster = new THREE.Raycaster()

  private readonly pointer = new THREE.Vector2()

  constructor(
    private readonly host: HTMLElement,
    private readonly options: PlantSceneRendererOptions
  ) {
    this.init()
  }

  /**
   * 应用一份场景快照：首次创建几何体，之后只更新状态颜色与标注文本。
   */
  update(snapshot: SceneSnapshot): void {
    if (!this.scene || !this.renderer) {
      return
    }
    const visibleCodes = new Set<string>()
    for (const device of snapshot.devices) {
      const layout = SCENE_NODES[device.code]
      if (!layout) {
        continue
      }
      visibleCodes.add(device.code)
      const kind = layout.kind ?? DEVICE_KIND_BY_TYPE[device.typeCode ?? ''] ?? 'meter'
      let visual = this.visuals.get(device.code)
      if (!visual) {
        visual = this.createDeviceVisual(device, layout, kind)
        this.visuals.set(device.code, visual)
      }
      this.applyStatus(visual, device.runStatus)
      this.updateLabel(visual, device, layout.labelPoints)
    }

    for (const [code, visual] of this.visuals.entries()) {
      if (!visibleCodes.has(code)) {
        this.scene.remove(visual.group)
        this.scene.remove(visual.label)
        visual.label.element.remove()
        disposeObject(visual.group)
        this.visuals.delete(code)
      }
    }
  }

  dispose(): void {
    window.cancelAnimationFrame(this.frameId)
    this.resizeObserver?.disconnect()
    this.resizeObserver = null
    this.renderer?.domElement.removeEventListener('click', this.handleClick)
    if (this.scene) {
      disposeObject(this.scene)
    }
    this.renderer?.dispose()
    this.renderer?.domElement.remove()
    this.labelRenderer?.domElement.remove()
    this.visuals.clear()
    this.renderer = null
    this.labelRenderer = null
    this.scene = null
    this.camera = null
  }

  private init(): void {
    const width = this.host.clientWidth || 960
    const height = this.host.clientHeight || 560
    const aspect = width / height
    this.scene = new THREE.Scene()
    this.camera = new THREE.OrthographicCamera(
      (-VIEW_SIZE * aspect) / 2,
      (VIEW_SIZE * aspect) / 2,
      VIEW_SIZE / 2,
      -VIEW_SIZE / 2,
      0.1,
      200
    )
    this.camera.position.set(14, 14, 14)
    this.camera.lookAt(0, 0.2, 0)

    try {
      this.renderer = new THREE.WebGLRenderer({ antialias: true, alpha: true })
    } catch {
      this.options.onUnsupported()
      return
    }
    this.renderer.setPixelRatio(Math.min(window.devicePixelRatio, 2))
    this.renderer.setSize(width, height)
    this.renderer.shadowMap.enabled = true
    this.renderer.shadowMap.type = THREE.PCFSoftShadowMap
    this.renderer.outputColorSpace = THREE.SRGBColorSpace
    this.host.appendChild(this.renderer.domElement)

    this.labelRenderer = new CSS2DRenderer()
    this.labelRenderer.setSize(width, height)
    this.labelRenderer.domElement.className = 'plant-scene__labels'
    this.host.appendChild(this.labelRenderer.domElement)

    this.buildEnvironment()
    this.buildPipes()
    this.buildAreaLabels()

    this.renderer.domElement.addEventListener('click', this.handleClick)
    this.resizeObserver = new ResizeObserver(() => this.resize())
    this.resizeObserver.observe(this.host)
    this.resize()
    this.renderLoop()
  }

  private buildEnvironment(): void {
    if (!this.scene) {
      return
    }
    const groundMaterial = new THREE.MeshStandardMaterial({ color: 0xf1f5fc, roughness: 0.92, metalness: 0.02 })
    const ground = new THREE.Mesh(new THREE.BoxGeometry(19, 0.3, 13), groundMaterial)
    ground.position.set(0, -0.15, 0)
    ground.receiveShadow = true
    this.scene.add(ground)

    const edge = new THREE.LineSegments(
      new THREE.EdgesGeometry(ground.geometry),
      new THREE.LineBasicMaterial({ color: 0xc3d4ee })
    )
    edge.position.copy(ground.position)
    this.scene.add(edge)

    const grid = new THREE.GridHelper(19, 19, 0xc9d8f0, 0xdde7f6)
    grid.position.y = 0.02
    grid.scale.z = 13 / 19
    this.scene.add(grid)

    this.addZonePad(-3.6, 0.2, 8.6, 9.6, 0x2f6bff)
    this.addZonePad(3.3, 0.2, 7.2, 9.6, 0xf79009)

    this.scene.add(new THREE.AmbientLight(0xffffff, 1.5))

    const sun = new THREE.DirectionalLight(0xffffff, 2.1)
    sun.position.set(11, 18, 13)
    sun.castShadow = true
    sun.shadow.mapSize.set(2048, 2048)
    sun.shadow.camera.left = -13
    sun.shadow.camera.right = 13
    sun.shadow.camera.top = 13
    sun.shadow.camera.bottom = -13
    sun.shadow.camera.near = 1
    sun.shadow.camera.far = 60
    this.scene.add(sun)

    const fill = new THREE.DirectionalLight(0xdbe8ff, 0.75)
    fill.position.set(-12, 8, -10)
    this.scene.add(fill)
  }

  private addZonePad(x: number, z: number, width: number, depth: number, color: number): void {
    if (!this.scene) {
      return
    }
    const pad = new THREE.Mesh(
      new THREE.PlaneGeometry(width, depth),
      new THREE.MeshBasicMaterial({ color, transparent: true, opacity: 0.035, depthWrite: false })
    )
    pad.rotation.x = -Math.PI / 2
    pad.position.set(x, 0.012, z)
    this.scene.add(pad)
  }

  private buildPipes(): void {
    if (!this.scene) {
      return
    }
    for (const pipe of SCENE_PIPES) {
      const points = pipe.points.map(([x, y, z]) => new THREE.Vector3(x, y, z))
      const curve = new THREE.CatmullRomCurve3(points, false, 'catmullrom', 0.08)
      const geometry = new THREE.TubeGeometry(curve, Math.max(12, points.length * 8), pipe.radius ?? 0.055, 7, false)
      const material = new THREE.MeshStandardMaterial({ color: pipe.color, roughness: 0.32, metalness: 0.18 })
      const mesh = new THREE.Mesh(geometry, material)
      mesh.receiveShadow = true
      this.scene.add(mesh)
    }
  }

  private buildAreaLabels(): void {
    if (!this.scene) {
      return
    }
    for (const area of SCENE_AREA_LABELS) {
      const element = document.createElement('div')
      element.className = 'plant-area'
      element.textContent = area.text
      const label = new CSS2DObject(element)
      label.position.set(...area.position)
      this.scene.add(label)
    }
  }

  private createDeviceVisual(
    device: SceneDevice,
    layout: SceneNodeLayout,
    kind: SceneNodeKind
  ): DeviceVisual {
    const materials: THREE.MeshStandardMaterial[] = []
    const group = buildDeviceMesh(kind, materials)
    group.position.set(...layout.position)
    group.scale.setScalar(layout.scale)
    group.userData.deviceCode = device.code
    group.traverse((object) => {
      if (object instanceof THREE.Mesh) {
        object.castShadow = true
        object.receiveShadow = true
      }
    })
    this.scene?.add(group)

    const element = document.createElement('div')
    element.className = 'plant-label'
    const name = document.createElement('span')
    name.className = 'plant-label__name'
    const value = document.createElement('strong')
    value.className = 'plant-label__value'
    element.append(name, value)

    const label = new CSS2DObject(element)
    label.position.set(
      layout.position[0],
      layout.position[1] + KIND_HEIGHT[kind] * layout.scale + (layout.labelOffsetY ?? 0.42),
      layout.position[2]
    )
    this.scene?.add(label)

    return { group, label, labelName: name, labelValue: value, materials }
  }

  private applyStatus(visual: DeviceVisual, runStatus: string): void {
    const meta = deviceStatusMeta(runStatus)
    for (const material of visual.materials) {
      material.color.setHex(meta.color)
      material.emissive.setHex(meta.emissive)
      material.emissiveIntensity = meta.intensity
    }
    visual.label.element.dataset.status = runStatus
    visual.label.element.style.borderLeftColor = meta.css
  }

  private updateLabel(visual: DeviceVisual, device: SceneDevice, labelPoints: string[]): void {
    visual.labelName.textContent = device.name
    const values: string[] = []
    for (const code of labelPoints) {
      const point = device.points.find((item) => item.code === code)
      if (point) {
        values.push(formatScenePoint(point))
      }
    }
    visual.labelValue.textContent = values.length > 0
      ? values.join(' · ')
      : deviceStatusMeta(device.runStatus).label
  }

  private resize(): void {
    if (!this.camera || !this.renderer || !this.labelRenderer) {
      return
    }
    const width = this.host.clientWidth || 1
    const height = this.host.clientHeight || 1
    const aspect = width / height
    this.camera.left = (-VIEW_SIZE * aspect) / 2
    this.camera.right = (VIEW_SIZE * aspect) / 2
    this.camera.top = VIEW_SIZE / 2
    this.camera.bottom = -VIEW_SIZE / 2
    this.camera.updateProjectionMatrix()
    this.renderer.setSize(width, height)
    this.labelRenderer.setSize(width, height)
  }

  private readonly renderLoop = (): void => {
    this.frameId = window.requestAnimationFrame(this.renderLoop)
    if (this.renderer && this.scene && this.camera) {
      this.renderer.render(this.scene, this.camera)
    }
    if (this.labelRenderer && this.scene && this.camera) {
      this.labelRenderer.render(this.scene, this.camera)
    }
  }

  private readonly handleClick = (event: MouseEvent): void => {
    if (!this.renderer || !this.camera) {
      return
    }
    const rect = this.renderer.domElement.getBoundingClientRect()
    this.pointer.x = ((event.clientX - rect.left) / rect.width) * 2 - 1
    this.pointer.y = -((event.clientY - rect.top) / rect.height) * 2 + 1
    this.raycaster.setFromCamera(this.pointer, this.camera)
    const hits = this.raycaster.intersectObjects(
      Array.from(this.visuals.values()).map((visual) => visual.group),
      true
    )
    const hit = hits[0]
    if (!hit) {
      return
    }
    let target: THREE.Object3D | null = hit.object
    while (target && !target.userData.deviceCode) {
      target = target.parent
    }
    const code = target?.userData.deviceCode
    if (typeof code === 'string') {
      this.options.onClickDevice(code)
    }
  }
}

function buildDeviceMesh(kind: SceneNodeKind, materials: THREE.MeshStandardMaterial[]): THREE.Group {
  const group = new THREE.Group()
  const main = new THREE.MeshStandardMaterial({ color: 0x2f6bff, roughness: 0.42, metalness: 0.3 })
  materials.push(main)
  const dark = new THREE.MeshStandardMaterial({ color: 0x33415c, roughness: 0.55, metalness: 0.35 })
  const light = new THREE.MeshStandardMaterial({ color: 0x64748b, roughness: 0.5, metalness: 0.35 })

  switch (kind) {
    case 'pump':
      addBox(group, [1.05, 0.12, 0.8], [0, 0.06, 0], dark)
      addCylinder(group, 0.26, 0.9, [0, 0.4, 0], [0, 0, Math.PI / 2], main)
      addBox(group, [0.4, 0.34, 0.4], [0.4, 0.4, 0], main)
      addCylinder(group, 0.085, 0.34, [-0.38, 0.6, 0], null, light)
      addCylinder(group, 0.085, 0.34, [0.38, 0.6, 0], null, light)
      addCylinder(group, 0.05, 0.5, [0, 0.78, 0], null, light)
      break
    case 'heatPump':
      addBox(group, [1.9, 0.14, 1.25], [0, 0.07, 0], dark)
      addBox(group, [1.55, 1.0, 1.0], [0, 0.64, 0], main)
      addCylinder(group, 0.32, 0.12, [-0.38, 1.2, 0], null, light)
      addCylinder(group, 0.32, 0.12, [0.38, 1.2, 0], null, light)
      addBox(group, [1.6, 0.1, 1.05], [0, 1.12, 0], dark)
      addCylinder(group, 0.07, 0.55, [-0.65, 0.55, 0.42], null, light)
      addCylinder(group, 0.07, 0.55, [0.65, 0.55, 0.42], null, light)
      break
    case 'boiler':
      addCylinder(group, 0.72, 0.16, [0, 0.08, 0], null, dark, 24)
      addCylinder(group, 0.55, 1.75, [0, 1.0, 0], null, main)
      addCylinder(group, 0.48, 0.18, [0, 1.95, 0], null, dark)
      addTorus(group, 0.57, 0.025, [0, 0.62, 0], light)
      addTorus(group, 0.57, 0.025, [0, 1.4, 0], light)
      addBox(group, [0.25, 0.35, 0.12], [0.6, 1.0, 0.35], dark)
      addCylinder(group, 0.08, 0.65, [0.45, 0.35, -0.4], null, light)
      break
    case 'aux':
      addBox(group, [1.2, 0.1, 0.8], [0, 0.05, 0], dark)
      addBox(group, [1.0, 0.62, 0.62], [0, 0.42, 0], main)
      addCylinder(group, 0.17, 0.55, [0.36, 0.55, 0.25], [0, 0, Math.PI / 2], light)
      addBox(group, [0.28, 0.36, 0.2], [-0.3, 0.62, 0.32], dark)
      break
    case 'tank':
      addCylinder(group, 0.86, 0.12, [0, 0.06, 0], null, dark, 28)
      addCylinder(group, 0.72, 1.35, [0, 0.78, 0], null, main, 28)
      addSphere(group, 0.72, [0, 1.45, 0], main, 24)
      addTorus(group, 0.74, 0.025, [0, 0.45, 0], light)
      addTorus(group, 0.74, 0.025, [0, 1.1, 0], light)
      addCylinder(group, 0.06, 1.4, [0.62, 0.8, 0], null, light)
      break
    case 'heatExchanger':
      addBox(group, [1.4, 0.1, 0.8], [0, 0.05, 0], dark)
      addBox(group, [1.05, 0.85, 0.55], [0, 0.55, 0], dark)
      for (let index = 0; index < 6; index += 1) {
        addBox(group, [0.92, 0.07, 0.68], [0, 0.28 + index * 0.1, 0], main)
      }
      addCylinder(group, 0.08, 0.45, [-0.45, 0.35, 0.42], null, light)
      addCylinder(group, 0.08, 0.45, [0.45, 0.35, -0.42], null, light)
      break
    case 'wasteHeat':
      addBox(group, [1.5, 0.12, 1.0], [0, 0.06, 0], dark)
      addBox(group, [1.25, 0.9, 0.85], [0, 0.57, 0], main)
      addCylinder(group, 0.18, 0.65, [0.38, 1.32, -0.2], null, light)
      addBox(group, [1.28, 0.08, 0.9], [0, 1.0, 0], dark)
      addCylinder(group, 0.06, 0.5, [-0.5, 0.4, 0.35], null, light)
      break
    case 'meter':
      addBox(group, [0.5, 0.12, 0.5], [0, 0.06, 0], dark)
      addCylinder(group, 0.18, 0.5, [0, 0.35, 0], null, light)
      addBox(group, [0.42, 0.28, 0.22], [0, 0.72, 0], main)
      break
  }
  return group
}

function addBox(
  group: THREE.Group,
  size: [number, number, number],
  position: [number, number, number],
  material: THREE.Material
): THREE.Mesh {
  const mesh = new THREE.Mesh(new THREE.BoxGeometry(...size), material)
  mesh.position.set(...position)
  group.add(mesh)
  return mesh
}

function addCylinder(
  group: THREE.Group,
  radius: number,
  height: number,
  position: [number, number, number],
  rotation: [number, number, number] | null,
  material: THREE.Material,
  segments = 18
): THREE.Mesh {
  const mesh = new THREE.Mesh(new THREE.CylinderGeometry(radius, radius, height, segments), material)
  mesh.position.set(...position)
  if (rotation) {
    mesh.rotation.set(...rotation)
  }
  group.add(mesh)
  return mesh
}

function addSphere(
  group: THREE.Group,
  radius: number,
  position: [number, number, number],
  material: THREE.Material,
  segments = 20
): THREE.Mesh {
  const mesh = new THREE.Mesh(new THREE.SphereGeometry(radius, segments, segments), material)
  mesh.position.set(...position)
  group.add(mesh)
  return mesh
}

function addTorus(
  group: THREE.Group,
  radius: number,
  tube: number,
  position: [number, number, number],
  material: THREE.Material
): THREE.Mesh {
  const mesh = new THREE.Mesh(new THREE.TorusGeometry(radius, tube, 8, 36), material)
  mesh.rotation.x = Math.PI / 2
  mesh.position.set(...position)
  group.add(mesh)
  return mesh
}

function disposeObject(root: THREE.Object3D): void {
  root.traverse((object) => {
    if (object instanceof THREE.Mesh || object instanceof THREE.LineSegments) {
      object.geometry.dispose()
      const materials = Array.isArray(object.material) ? object.material : [object.material]
      materials.forEach((material) => material.dispose())
    }
  })
}
