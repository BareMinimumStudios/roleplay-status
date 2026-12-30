import re

def legacy(s,name):
    s=s.replace("ResourceLocation.fromNamespaceAndPath","ResourceLocation").replace("RegistryFriendlyByteBuf","FriendlyByteBuf").replace("net.minecraft.network.codec.StreamCodec","net.bms.roleplay_status.network.StreamCodec").replace("net.minecraft.network.protocol.common.custom.CustomPacketPayload","net.bms.roleplay_status.network.CustomPacketPayload")
    s=s.replace("import net.minecraft.util.datafix.DataFixTypes","").replace(", registries: HolderLookup.Provider","")
    s=re.sub(r'        val FACTORY = Factory.*\n','',s).replace('private fun load(tag:', 'fun load(tag:').replace('StatusData.FACTORY, "roleplay_status"', 'StatusData::load, ::StatusData, "roleplay_status"')
    if name.startswith('Fabric'):
        s=re.sub('.*PayloadTypeRegistry.*\n','',s)
        s=s.replace("import net.bms.roleplay_status.network.StatusPayloads","import net.bms.roleplay_status.network.StatusPayloads\nimport net.bms.roleplay_status.network.LegacyWire")
        s=s.replace("ServerPlayNetworking.send(player, packet)", "ServerPlayNetworking.send(player, packet.type().id, LegacyWire.encode(packet))")
        s=re.sub(r'ClientPlayNetworking.send\((it|StatusPayloads.Hello\(\))\)', r'ClientPlayNetworking.send(\1.type().id, LegacyWire.encode(\1))',s)
        s=re.sub(r'canSend\((player, )?([\w.]+)\)',r'canSend(\1\2.id)',s)
        s=re.sub(r'ServerPlayNetworking.registerGlobalReceiver\(([\w.]+)\) \{ packet, context ->',r'ServerPlayNetworking.registerGlobalReceiver(\1.id) { server, player, _, buffer, _ ->\n            val packet = \1_CODEC.decode(buffer)',s)
        s=re.sub(r'ClientPlayNetworking.registerGlobalReceiver\(([\w.]+)\) \{ packet, context ->',r'ClientPlayNetworking.registerGlobalReceiver(\1.id) { client, _, buffer, _ ->\n            val packet = \1_CODEC.decode(buffer)',s)
        s=s.replace('DicePayload.TYPE_CODEC','DicePayload.CODEC').replace('context.player()', 'player').replace('context.server()', 'server').replace('context.client()', 'client')
    if name.startswith('NeoForge'):
        s=s.replace('net.neoforged.neoforge','net.minecraftforge').replace('net.neoforged','net.minecraftforge').replace('NeoForge.EVENT_BUS','MinecraftForge.EVENT_BUS').replace('common.NeoForge','common.MinecraftForge').replace('event.tick.ServerTickEvent','event.TickEvent.ServerTickEvent').replace('client.event.ClientTickEvent','event.TickEvent.ClientTickEvent').replace('ServerTickEvent.Post','ServerTickEvent').replace('ClientTickEvent.Post','ClientTickEvent')
        s=s.replace('ServerStatuses.tick(it.server)','if (it.phase == net.minecraftforge.event.TickEvent.Phase.END) ServerStatuses.tick(it.server)').replace('ClientStatusRuntime.tick()', 'if (it.phase == net.minecraftforge.event.TickEvent.Phase.END) ClientStatusRuntime.tick()')
        if name == 'NeoForgeEntrypoint.kt':
            s=s.replace('import net.minecraftforge.bus.api.IEventBus','import thedarkcolour.kotlinforforge.KotlinModLoadingContext')
        s=s.replace('class NeoForgeEntrypoint(bus: IEventBus) {','class NeoForgeEntrypoint {\n    private val bus = KotlinModLoadingContext.get().getKEventBus()')
        s=s.replace('if (player.connection.hasChannel(DicePayload.TYPE)) ','').replace('PacketDistributor.sendToPlayer(player, packet)','ForgeWire.send(player, packet)').replace('PacketDistributor.sendToServer','ForgeWire.channel.sendToServer')
        s=re.sub(r'        bus.addListener<RegisterPayloadHandlersEvent>.*?        NeoForge.EVENT_BUS|        bus.addListener<RegisterPayloadHandlersEvent>.*?        MinecraftForge.EVENT_BUS','        ForgeWire.register()\n        MinecraftForge.EVENT_BUS',s,flags=re.S)
        s=re.sub(r'import .*RegisterPayloadHandlersEvent\n','',s)
    s=s.replace("NbtIo.read(file)", "NbtIo.read(file.toFile())").replace('PlainTextContents','LiteralContents').replace('moveCursorToStart(false)','moveCursorToStart()')
    s=s.replace('run.withColor(it)','run.withStyle { style -> style.withColor(it) }').replace('.withColor(color(mode))','.withStyle { it.withColor(color(mode)) }')
    s=s.replace('type.chatType().`is`(', 'sender.level().registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.CHAT_TYPE).getResourceKey(type.chatType()).get().equals(')
    s=re.sub(r'(renderBackground\(\w+: GuiGraphics), mouseX: Int, mouseY: Int, delta: Float',r'\1',s)
    s=re.sub(r'(super.renderBackground\(\w+), mouseX, mouseY, delta',r'\1',s)
    s=re.sub(r'        super.render\((\w+),',r'        renderBackground(\1)\n        super.render(\1,',s) if 'override fun renderBackground' in s else s
    return s.replace('net.minecraftforge.bus.api','net.minecraftforge.eventbus.api')
