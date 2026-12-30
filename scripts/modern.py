import re

def adapt(s, name, mc):
    s=s.replace('ResourceLocation','Identifier').replace('GuiGraphics','GuiGraphicsExtractor').replace('net.minecraft.Util','net.minecraft.util.Util')
    s=s.replace('.serverLevel()', '.level()').replace('.location()', '.identifier()')
    s=re.sub(r'\b(player|p|sender)\.server\b',r'\1.level().server',s)
    s=s.replace('source.onlinePlayerNames','source.server.playerNames').replace('SharedSuggestionProvider','SuggestionContext').replace('commands.SuggestionContext','commands.suggestions.SuggestionContext').replace('ClientSuggestionProvider;', 'ClientSuggestionContext;').replace('ClientSuggestionProvider.class','ClientSuggestionContext.class')
    s=s.replace('listener.commands.root.getChild("rpwaypoint")?.getChild("saved") == null','!ClientStatusRuntime.ready')
    if mc != '26.3':
        # Minecraft's serializable arguments are required when building the command tree.
        if name in ('Identities.kt', 'DiceCommands.kt', 'WaypointCommands.kt'):
            s=s.replace('import com.mojang.brigadier.arguments.StringArgumentType', 'import net.minecraft.commands.arguments.StringArgument' + ('\nimport com.mojang.brigadier.arguments.StringArgumentType' if 'escapeIfRequired' in s else ''))
            s=re.sub(r'StringArgumentType\.(?!escapeIfRequired)', 'StringArgument.', s)
        if name == 'ProximityChat.kt':
            s=s.replace('com.mojang.brigadier.arguments.IntegerArgumentType', 'net.minecraft.commands.arguments.IntegerArgument').replace('IntegerArgumentType.', 'IntegerArgument.')
        if '.suggests {' in s:
            s=s.replace('import com.mojang.brigadier.CommandDispatcher', 'import net.bms.roleplay_status.command.serverSuggestions\nimport com.mojang.brigadier.CommandDispatcher')
            s=s.replace('.suggests {', '.serverSuggestions {')
            s=s.replace('serverSuggestions { context, builder ->', 'serverSuggestions { sender, builder ->')
            s=s.replace('val source = context.source', 'val source = sender', 1) if name=='WaypointCommands.kt' else s
            s=s.replace('context.source.server.playerNames', 'sender.server.playerNames').replace('context.source.textName', 'sender.textName')
            s=s.replace('context.source.server.levelKeys()', 'sender.server.levelKeys()')
        if name == 'Identities.kt':
            s=s.replace('import net.minecraft.commands.Commands', 'import net.minecraft.commands.Commands\nimport net.minecraft.server.permissions.PermissionCheck\nimport net.minecraft.server.permissions.Permissions')
            s=s.replace('.requires { it.hasPermission(2) }', '.requires(Commands.hasPermission(PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER)))')
        # Monitor permission depends on the live configuration, so check it on execution.
        if name == 'ProximityChat.kt':
            s=s.replace('.requires { it.player?.let(::staff) == true }.executes {', '.executes {')
            s=s.replace('val off = mutedMonitor.add(p.uuid)', """if (!staff(p)) {
                it.source.sendFailure(Component.literal("Chat monitoring is unavailable to you."))
                return@executes 0
            }
            val off = mutedMonitor.add(p.uuid)""")
    s=s.replace('.hasPermissions(2)', '.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER)').replace('it.hasPermission(2)','it.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER)')
    s=s.replace('player.hasPermissions(config.operatorLevel.get())','''player.permissions().hasPermission(when (config.operatorLevel.get()) {
        1 -> net.minecraft.server.permissions.Permissions.COMMANDS_MODERATOR
        3 -> net.minecraft.server.permissions.Permissions.COMMANDS_ADMIN
        4 -> net.minecraft.server.permissions.Permissions.COMMANDS_OWNER
        else -> net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER
    })''')
    s=re.sub(r'displayClientMessage\((.*), true\)',r'sendOverlayMessage(\1)',s)
    s=re.sub(r'displayClientMessage\((.*), false\)',r'sendSystemMessage(\1)',s)
    if name=='StatusData.kt':
        s=s.replace('override fun save(tag: CompoundTag, registries: HolderLookup.Provider)','private fun encode(tag: CompoundTag)').replace('Factory(::StatusData, { tag, _ -> load(tag) }, DataFixTypes.LEVEL)','''net.minecraft.world.level.saveddata.SavedDataType(
            net.minecraft.resources.Identifier.withDefaultNamespace("roleplay_status"), ::StatusData,
            CompoundTag.CODEC.xmap(::load, { it.encode(CompoundTag()) }))''')
        s=s.replace('.getCompound(','.getCompoundOrEmpty(').replace('.allKeys','.keySet()').replace('.getInt(key)', '.getIntOr(key, -1)').replace('.getBoolean("noSleep")','.getBooleanOr("noSleep", false)').replace('.asString ', '.asString().orElse("") ')
        s=re.sub(r'\.getString\((".*?")\)',r'.getStringOr(\1, "")',s)
        s=re.sub(r'\.getList\((".*?"), 8\)',r'.getListOrEmpty(\1)',s)
    s=s.replace('StatusData.FACTORY, "roleplay_status"','StatusData.FACTORY')
    s=s.replace('net.minecraft.client.GuiMessage','net.minecraft.client.multiplayer.chat.GuiMessage')
    s=s.replace('client.gui.chat','client.hud.chat').replace('client.gui.guiTicks','client.hud.guiTicks').replace('chat.addMessage(', 'chat.addClientSystemMessage(')
    s=s.replace('mc.options.hideGui','mc.hud.isHidden').replace('.setScreen(','.gui.setScreen(')
    s=re.sub(r'\b(client|mc)\.screen\b',r'\1.gui.screen()',s)
    s=s.replace('.drawString(','.text(').replace('.drawCenteredString(','.centeredText(')
    s=s.replace('pushPose()', 'pushMatrix()').replace('popPose()', 'popMatrix()')
    s=re.sub(r'(\.pose\(\)\.(?:translate|scale)\(.*), *[01]f\)',r'\1)',s)
    s=s.replace('isHoveredOrFocused','(isHovered() || isFocused)').replace('.visible','.isVisible').replace('visible && active','isVisible && active')
    s=re.sub(r'override fun (renderWidget|renderBackground|render)\((\w+): GuiGraphicsExtractor, .*?\)',lambda m:'override fun '+dict(render='extractRenderState',renderWidget='extractWidgetRenderState',renderBackground='extractBackground')[m[1]]+'('+m[2]+': GuiGraphicsExtractor)',s)
    s=re.sub(r'super.render(Widget|Background|)\((\w+), .*?\)',lambda m:'super.extract'+{'Widget':'WidgetRenderState','Background':'Background','':'RenderState'}[m[1]]+'('+m[2]+')',s)
    if name=='MenuStyle.kt':
        a,b=s.split('class MenuButton(')
        s=a+'class MenuButton('+b.replace('extractWidgetRenderState','extractContents')
    s=re.sub(r'override fun key(Pressed|Released)\(.*?\)',r'override fun key\1(event: net.minecraft.client.input.KeyEvent)',s)
    s=re.sub(r'(KEY.matches|super.keyPressed|super.keyReleased)\(key.*?\)',r'\1(event)',s)
    for method,extra,args in [('mouseClicked',', twice: Boolean',', twice'),('mouseDragged',', dx: Double, dy: Double',', dx, dy'),('mouseReleased','','')]:
        s=re.sub(r'override fun '+method+r'\(.*?\): Boolean \{','override fun '+method+'(event: net.minecraft.client.input.MouseButtonEvent'+extra+'): Boolean {\n        val mouseX = event.x()\n        val mouseY = event.y()\n        val button = event.button()',s)
        s=re.sub(r'super.'+method+r'\(mouseX, .*?\)','super.'+method+'(event'+args+')',s)
    s=s.replace('import org.lwjgl.glfw.GLFW','').replace('GLFW.GLFW_KEY_RIGHT_ALT','346').replace('GLFW.GLFW_KEY_U','85').replace('GLFW.GLFW_KEY_Y','89')
    s=s.replace('"key.categories.roleplay_status"','ClientStatusRuntime.category').replace('object ClientStatusRuntime {','object ClientStatusRuntime {\n    val category = KeyMapping.Category.register(net.minecraft.resources.Identifier.fromNamespaceAndPath("roleplay_status", "main"))')
    s=s.replace('val FONT = Identifier.fromNamespaceAndPath(RoleplayStatus.MOD_ID, "indicator")','val FONT = net.minecraft.network.chat.FontDescription.Resource(Identifier.fromNamespaceAndPath(RoleplayStatus.MOD_ID, "indicator"))').replace('Style.DEFAULT_FONT','net.minecraft.network.chat.FontDescription.DEFAULT').replace('HoverEvent(HoverEvent.Action.SHOW_TEXT, ','HoverEvent.ShowText(')
    s=s.replace('playC2S()', 'serverboundPlay()').replace('playS2C()', 'clientboundPlay()')
    s=s.replace('keybinding','keymapping').replace('KeyBinding','KeyMapping').replace('rendering.v1.HudRenderCallback','rendering.v1.hud.HudElementRegistry').replace('HudRenderCallback.EVENT.register','HudElementRegistry.addLast(net.minecraft.resources.Identifier.fromNamespaceAndPath("roleplay_status","hud"))')
    s=s.replace('minecraft?.gui.setScreen','minecraft?.gui?.setScreen').replace('client.hud.', 'client.gui.hud.').replace('mc.hud.', 'mc.gui.hud.').replace('line.addedTime ', 'line.addedTime() ')
    s=s.replace('UUID.fromString(it.asString)', 'UUID.fromString(it.asString().orElse(""))').replace('it.encode(CompoundTag()) }))','it.encode(CompoundTag()) }), DataFixTypes.LEVEL)')
    s=s.replace('method = "render",','method = "extractRenderState",')
    if mc=='26.3':
        s=s.replace('commands.suggestions.SuggestionContext','commands.SharedSuggestionProvider').replace('SuggestionContext','SharedSuggestionProvider').replace('ClientSharedSuggestionProvider','ClientSuggestionProvider').replace('.isVisible','.visible')
        s=re.sub(r'((?:override fun|super\.)(?: ?extract(?:WidgetRenderState|RenderState|Contents|Background))\(\w+)(: GuiGraphicsExtractor)?\)',lambda m:m[1]+(': GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float)' if m[2] else ', mouseX, mouseY, delta)'),s)
    else:
        s=s.replace('method = "extractRenderState",', 'method = "extractContents",')
        s=s.replace('{ graphics, _ -> DiceOverlay','{ graphics -> DiceOverlay')
    if name=='NeoForgeClient.kt':
        event='RegisterGuiLayersEvent' if mc=='26.3' else 'RegisterHudLayersEvent'
        params='g, _' if mc=='26.3' else 'g'
        s=s.replace('net.neoforged.neoforge.network.PacketDistributor','net.neoforged.neoforge.client.network.ClientPacketDistributor').replace('PacketDistributor.sendToServer','ClientPacketDistributor.sendToServer')
        s=re.sub(r'NeoForge.EVENT_BUS.addListener<RenderGuiEvent.Post>.*', 'bus.addListener<'+event+'> { event ->\n            event.registerAboveAll(net.minecraft.resources.Identifier.fromNamespaceAndPath("roleplay_status", "hud")) { '+params+' -> DiceOverlay.render(g); ChatWheel.hud(g) }\n        }',s).replace('event.RenderGuiEvent','event.'+event)
    return s.replace("FMLEnvironment.dist == Dist.CLIENT","FMLEnvironment.getDist() == Dist.CLIENT")
